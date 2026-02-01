package com.dunewave.dossier.application.usecase.process;

import com.dunewave.dossier.application.dto.command.CreateProcessCommand;
import com.dunewave.dossier.application.dto.command.UpdateProcessStatusCommand;
import com.dunewave.dossier.application.dto.result.ProcessResult;
import com.dunewave.dossier.application.mapper.ProcessMapper;
import com.dunewave.dossier.domain.exception.EntityNotFoundException;
import com.dunewave.dossier.domain.exception.InvalidOperationException;
import com.dunewave.dossier.domain.model.common.PageRequest;
import com.dunewave.dossier.domain.model.common.PageResult;
import com.dunewave.dossier.domain.model.customer.Customer;
import com.dunewave.dossier.domain.model.document.DocumentTag;
import com.dunewave.dossier.domain.model.document.TagCustomization;
import com.dunewave.dossier.domain.model.document.Template;
import com.dunewave.dossier.domain.model.process.DocumentProcess;
import com.dunewave.dossier.domain.model.process.ProcessPayload;
import com.dunewave.dossier.domain.model.process.ProcessStatus;
import com.dunewave.dossier.domain.model.user.User;
import com.dunewave.dossier.application.port.in.process.CreateDocumentProcessUseCase;
import com.dunewave.dossier.domain.port.out.persistence.*;
import com.dunewave.dossier.domain.service.PayloadBuilderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional
public class CreateDocumentProcessUseCaseImpl implements CreateDocumentProcessUseCase {

    private final DocumentProcessRepository processRepository;
    private final CustomerRepository customerRepository;
    private final TemplateRepository templateRepository;
    private final UserRepository userRepository;
    private final DocumentTagRepository tagRepository;
    private final TagCustomizationRepository customizationRepository;
    private final PayloadBuilderService payloadBuilder;
    private final ProcessMapper processMapper;

    public CreateDocumentProcessUseCaseImpl(DocumentProcessRepository processRepository,
                                             CustomerRepository customerRepository,
                                             TemplateRepository templateRepository,
                                             UserRepository userRepository,
                                             DocumentTagRepository tagRepository,
                                             TagCustomizationRepository customizationRepository,
                                             PayloadBuilderService payloadBuilder,
                                             ProcessMapper processMapper) {
        this.processRepository = processRepository;
        this.customerRepository = customerRepository;
        this.templateRepository = templateRepository;
        this.userRepository = userRepository;
        this.tagRepository = tagRepository;
        this.customizationRepository = customizationRepository;
        this.payloadBuilder = payloadBuilder;
        this.processMapper = processMapper;
    }

    @Override
    public ProcessResult create(CreateProcessCommand command) {
        log.info("Creating document process [customerId={}, templateId={}, userId={}]",
                command.customerId(), command.templateId(), command.userId());

        Customer customer = customerRepository.findById(command.customerId())
                .orElseThrow(() -> new EntityNotFoundException("Customer", command.customerId()));

        Template template = templateRepository.findById(command.templateId())
                .orElseThrow(() -> new EntityNotFoundException("Template", command.templateId()));

        User user = userRepository.findById(command.userId())
                .orElseThrow(() -> new EntityNotFoundException("User", command.userId()));

        if (!template.getCustomer().getId().equals(customer.getId())) {
            log.warn("Process creation failed - template mismatch [templateCustomerId={}, customerId={}]",
                    template.getCustomer().getId(), customer.getId());
            throw new InvalidOperationException("Template does not belong to customer");
        }

        if (!template.hasFile()) {
            log.warn("Process creation failed - template has no file [templateId={}]", template.getId());
            throw new InvalidOperationException("Template does not have a file uploaded");
        }

        List<DocumentTag> tags = tagRepository.findByCustomerId(customer.getId());
        List<TagCustomization> customizations = customizationRepository.findByTemplateId(template.getId());

        log.debug("Building payload [tagsCount={}, customizationsCount={}, hasOverrides={}]",
                tags.size(), customizations.size(), command.tagOverrides() != null && !command.tagOverrides().isEmpty());

        ProcessPayload payload;
        if (command.tagOverrides() != null && !command.tagOverrides().isEmpty()) {
            payload = payloadBuilder.buildWithOverrides(tags, customizations, command.tagOverrides());
        } else {
            payload = payloadBuilder.build(tags, customizations);
        }

        DocumentProcess process = DocumentProcess.create(customer, template, user, payload);
        process.validate();

        DocumentProcess saved = processRepository.save(process);

        log.info("Document process created successfully [id={}, customerId={}, templateId={}, status={}]",
                saved.getId(), customer.getId(), template.getId(), saved.getStatus());
        return processMapper.toResult(saved);
    }

    @Override
    public ProcessResult updateStatus(Long id, UpdateProcessStatusCommand command) {
        log.info("Updating process status [id={}, newStatus={}]", id, command.status());

        DocumentProcess process = processRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("DocumentProcess", id));

        ProcessStatus newStatus = ProcessStatus.valueOf(command.status());

        switch (newStatus) {
            case PROCESSING -> process.start();
            case FAILED -> process.fail(command.errorMessage());
            default -> {
                log.warn("Invalid status update attempt [id={}, status={}]", id, newStatus);
                throw new InvalidOperationException("Cannot manually set status to: " + newStatus);
            }
        }

        DocumentProcess saved = processRepository.save(process);
        log.info("Process status updated successfully [id={}, status={}]", saved.getId(), saved.getStatus());
        return processMapper.toResult(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public ProcessResult findById(Long id) {
        log.debug("Finding process by id [id={}]", id);

        DocumentProcess process = processRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("DocumentProcess", id));

        log.debug("Process found [id={}, status={}]", process.getId(), process.getStatus());
        return processMapper.toResult(process);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResult<ProcessResult> findByCustomerId(Long customerId, PageRequest pageRequest) {
        log.debug("Finding processes by customerId [customerId={}, page={}, size={}]",
                customerId, pageRequest.page(), pageRequest.size());

        PageResult<DocumentProcess> processes = processRepository.findByCustomerId(customerId, pageRequest);
        log.debug("Found {} processes for customer [customerId={}, totalElements={}]",
                processes.content().size(), customerId, processes.totalElements());
        return mapToProcessResultPage(processes);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResult<ProcessResult> findByStatus(String status, PageRequest pageRequest) {
        log.debug("Finding processes by status [status={}, page={}, size={}]",
                status, pageRequest.page(), pageRequest.size());

        ProcessStatus processStatus = ProcessStatus.valueOf(status);
        PageResult<DocumentProcess> processes = processRepository.findByStatus(processStatus, pageRequest);
        log.debug("Found {} processes with status [status={}, totalElements={}]",
                processes.content().size(), status, processes.totalElements());
        return mapToProcessResultPage(processes);
    }

    private PageResult<ProcessResult> mapToProcessResultPage(PageResult<DocumentProcess> processes) {
        List<ProcessResult> results = processes.content().stream()
                .map(processMapper::toResult)
                .collect(Collectors.toList());

        return new PageResult<>(
                results,
                processes.page(),
                processes.size(),
                processes.totalElements(),
                processes.totalPages(),
                processes.hasNext(),
                processes.hasPrevious()
        );
    }
}
