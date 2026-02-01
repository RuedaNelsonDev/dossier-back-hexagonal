package com.dunewave.dossier.application.usecase.document;

import com.dunewave.dossier.application.dto.command.*;
import com.dunewave.dossier.application.dto.result.TemplateResult;
import com.dunewave.dossier.application.dto.result.UploadUrlResult;
import com.dunewave.dossier.application.mapper.TemplateMapper;
import com.dunewave.dossier.domain.exception.DuplicateEntityException;
import com.dunewave.dossier.domain.exception.EntityNotFoundException;
import com.dunewave.dossier.domain.exception.InvalidOperationException;
import com.dunewave.dossier.domain.model.common.StorageLocation;
import com.dunewave.dossier.domain.model.customer.Customer;
import com.dunewave.dossier.domain.model.document.Template;
import com.dunewave.dossier.application.port.in.document.ManageTemplatesUseCase;
import com.dunewave.dossier.domain.port.out.persistence.CustomerRepository;
import com.dunewave.dossier.domain.port.out.persistence.TemplateRepository;
import com.dunewave.dossier.domain.port.out.config.StorageConfigPort;
import com.dunewave.dossier.domain.port.out.storage.FileStoragePort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@Transactional
public class ManageTemplatesUseCaseImpl implements ManageTemplatesUseCase {

    private final TemplateRepository templateRepository;
    private final CustomerRepository customerRepository;
    private final FileStoragePort fileStoragePort;
    private final TemplateMapper templateMapper;
    private final StorageConfigPort storageConfigPort;

    public ManageTemplatesUseCaseImpl(TemplateRepository templateRepository,
                                       CustomerRepository customerRepository,
                                       FileStoragePort fileStoragePort,
                                       TemplateMapper templateMapper,
                                       StorageConfigPort storageConfigPort) {
        this.templateRepository = templateRepository;
        this.customerRepository = customerRepository;
        this.fileStoragePort = fileStoragePort;
        this.templateMapper = templateMapper;
        this.storageConfigPort = storageConfigPort;
    }

    @Override
    public TemplateResult create(CreateTemplateCommand command) {
        log.info("Creating template [customerId={}, name={}]", command.customerId(), command.name());

        Customer customer = customerRepository.findById(command.customerId())
                .orElseThrow(() -> new EntityNotFoundException("Customer", command.customerId()));

        if (templateRepository.existsByNameAndCustomerId(command.name(), command.customerId())) {
            log.warn("Template creation failed - duplicate name [customerId={}, name={}]", command.customerId(), command.name());
            throw new DuplicateEntityException("Template", "name", command.name());
        }

        Template template = Template.create(
                customer,
                command.name(),
                command.description(),
                command.createdBy()
        );

        template.validate();
        Template saved = templateRepository.save(template);

        log.info("Template created successfully [id={}, name={}, customerId={}]", saved.getId(), saved.getName(), customer.getId());
        return templateMapper.toResult(saved);
    }

    @Override
    public TemplateResult update(Long id, UpdateTemplateCommand command) {
        log.info("Updating template [id={}, name={}]", id, command.name());

        Template template = templateRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Template", id));

        if (!template.getName().equals(command.name()) &&
                templateRepository.existsByNameAndCustomerId(command.name(), template.getCustomer().getId())) {
            log.warn("Template update failed - duplicate name [id={}, name={}]", id, command.name());
            throw new DuplicateEntityException("Template", "name", command.name());
        }

        template.update(
                command.name(),
                command.description(),
                command.updatedBy()
        );

        Template saved = templateRepository.save(template);
        log.info("Template updated successfully [id={}, name={}]", saved.getId(), saved.getName());
        return templateMapper.toResult(saved);
    }

    @Override
    public void delete(Long id) {
        log.info("Deleting template [id={}]", id);

        Template template = templateRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Template", id));

        template.deactivate();
        templateRepository.save(template);
        log.info("Template deleted successfully [id={}, name={}]", id, template.getName());
    }

    @Override
    @Transactional(readOnly = true)
    public TemplateResult findById(Long id) {
        log.debug("Finding template by id [id={}]", id);

        Template template = templateRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Template", id));

        log.debug("Template found [id={}, name={}]", template.getId(), template.getName());
        return templateMapper.toResult(template);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TemplateResult> findByCustomerId(Long customerId) {
        log.debug("Finding templates by customerId [customerId={}]", customerId);

        List<Template> templates = templateRepository.findByCustomerId(customerId);
        log.debug("Found {} templates for customer [customerId={}]", templates.size(), customerId);
        return templateMapper.toResultList(templates);
    }

    @Override
    public UploadUrlResult generateUploadUrls(Long id, FileUploadCommand command) {
        log.debug("Generating upload URL [templateId={}, fileName={}, contentType={}]", id, command.fileName(), command.contentType());

        Template template = templateRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Template", id));

        String s3Key = generateS3Key(template.getCustomer().getId(), command.fileName());
        String uploadUrl = fileStoragePort.getUploadUrl(s3Key, command.contentType());

        log.debug("Upload URL generated [templateId={}, s3Key={}]", id, s3Key);
        return new UploadUrlResult(
                uploadUrl,
                s3Key,
                command.fileName(),
                storageConfigPort.getPresignedUrlExpirationMinutes()
        );
    }

    @Override
    public void confirmFileUpload(Long id, ConfirmUploadCommand command) {
        log.info("Confirming file upload [templateId={}, fileName={}, fileSize={}]", id, command.fileName(), command.fileSize());

        Template template = templateRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Template", id));

        if (!fileStoragePort.exists(command.s3Key())) {
            log.warn("File upload confirmation failed - file not found [templateId={}, s3Key={}]", id, command.s3Key());
            throw new InvalidOperationException("File not found in storage: " + command.s3Key());
        }

        template.setFileInfo(
                command.fileName(),
                command.fileSize(),
                command.s3Key(),
                StorageLocation.S3
        );

        templateRepository.save(template);
        log.info("File upload confirmed successfully [templateId={}, fileName={}, s3Key={}]", id, command.fileName(), command.s3Key());
    }

    @Override
    @Transactional(readOnly = true)
    public String getDownloadUrl(Long id) {
        log.debug("Getting download URL [templateId={}]", id);

        Template template = templateRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Template", id));

        if (!template.hasFile()) {
            log.warn("Download URL request failed - no file [templateId={}]", id);
            throw new InvalidOperationException("Template does not have a file");
        }

        if (!template.isStoredInS3()) {
            log.warn("Download URL request failed - not in S3 [templateId={}]", id);
            throw new InvalidOperationException("Template file is not stored in S3");
        }

        String downloadUrl = fileStoragePort.getDownloadUrl(template.getS3Key());
        log.debug("Download URL generated [templateId={}, s3Key={}]", id, template.getS3Key());
        return downloadUrl;
    }

    private String generateS3Key(Long customerId, String fileName) {
        return String.format("templates/%d/%s_%s",
                customerId,
                UUID.randomUUID().toString(),
                fileName);
    }
}
