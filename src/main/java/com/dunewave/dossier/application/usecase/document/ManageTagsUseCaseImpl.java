package com.dunewave.dossier.application.usecase.document;

import com.dunewave.dossier.application.dto.command.CreateTagCommand;
import com.dunewave.dossier.application.dto.command.UpdateTagCommand;
import com.dunewave.dossier.application.dto.result.TagResult;
import com.dunewave.dossier.application.mapper.TagMapper;
import com.dunewave.dossier.domain.exception.DuplicateEntityException;
import com.dunewave.dossier.domain.exception.EntityNotFoundException;
import com.dunewave.dossier.domain.model.customer.Customer;
import com.dunewave.dossier.domain.model.document.DocumentTag;
import com.dunewave.dossier.domain.model.document.TagType;
import com.dunewave.dossier.application.port.in.document.ManageTagsUseCase;
import com.dunewave.dossier.domain.port.out.persistence.CustomerRepository;
import com.dunewave.dossier.domain.port.out.persistence.DocumentTagRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@Transactional
public class ManageTagsUseCaseImpl implements ManageTagsUseCase {

    private final DocumentTagRepository tagRepository;
    private final CustomerRepository customerRepository;
    private final TagMapper tagMapper;

    public ManageTagsUseCaseImpl(DocumentTagRepository tagRepository,
                                  CustomerRepository customerRepository,
                                  TagMapper tagMapper) {
        this.tagRepository = tagRepository;
        this.customerRepository = customerRepository;
        this.tagMapper = tagMapper;
    }

    @Override
    public TagResult create(CreateTagCommand command) {
        log.info("Creating tag [customerId={}, tag={}, typeId={}]", command.customerId(), command.tag(), command.typeId());

        Customer customer = customerRepository.findById(command.customerId())
                .orElseThrow(() -> new EntityNotFoundException("Customer", command.customerId()));

        if (tagRepository.existsByTagAndCustomerId(command.tag(), command.customerId())) {
            log.warn("Tag creation failed - duplicate tag [customerId={}, tag={}]", command.customerId(), command.tag());
            throw new DuplicateEntityException("DocumentTag", "tag", command.tag());
        }

        TagType type = TagType.fromId(command.typeId());

        DocumentTag tag = DocumentTag.create(
                customer,
                type,
                command.tag(),
                command.value(),
                command.defaultValue(),
                command.description(),
                command.createdBy()
        );

        tag.validate();
        DocumentTag saved = tagRepository.save(tag);

        log.info("Tag created successfully [id={}, tag={}, customerId={}]", saved.getId(), saved.getTag(), customer.getId());
        return tagMapper.toResult(saved);
    }

    @Override
    public TagResult update(Long id, UpdateTagCommand command) {
        log.info("Updating tag [id={}]", id);

        DocumentTag tag = tagRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("DocumentTag", id));

        tag.update(
                command.value(),
                command.defaultValue(),
                command.description(),
                command.updatedBy()
        );

        DocumentTag saved = tagRepository.save(tag);
        log.info("Tag updated successfully [id={}, tag={}]", saved.getId(), saved.getTag());
        return tagMapper.toResult(saved);
    }

    @Override
    public void delete(Long id) {
        log.info("Deleting tag [id={}]", id);

        DocumentTag tag = tagRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("DocumentTag", id));

        tag.deactivate();
        tagRepository.save(tag);
        log.info("Tag deleted successfully [id={}, tag={}]", id, tag.getTag());
    }

    @Override
    @Transactional(readOnly = true)
    public TagResult findById(Long id) {
        log.debug("Finding tag by id [id={}]", id);

        DocumentTag tag = tagRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("DocumentTag", id));

        log.debug("Tag found [id={}, tag={}]", tag.getId(), tag.getTag());
        return tagMapper.toResult(tag);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TagResult> findByCustomerId(Long customerId) {
        log.debug("Finding tags by customerId [customerId={}]", customerId);

        List<DocumentTag> tags = tagRepository.findByCustomerId(customerId);
        log.debug("Found {} tags for customer [customerId={}]", tags.size(), customerId);
        return tagMapper.toResultList(tags);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TagResult> findByCustomerIdAndTypeId(Long customerId, Short typeId) {
        log.debug("Finding tags by customerId and typeId [customerId={}, typeId={}]", customerId, typeId);

        List<DocumentTag> tags = tagRepository.findByCustomerIdAndTypeId(customerId, typeId);
        log.debug("Found {} tags for customer and type [customerId={}, typeId={}]", tags.size(), customerId, typeId);
        return tagMapper.toResultList(tags);
    }
}
