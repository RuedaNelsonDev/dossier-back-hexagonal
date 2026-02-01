package com.dunewave.dossier.application.usecase.document;

import com.dunewave.dossier.application.dto.command.CreateTagCustomizationCommand;
import com.dunewave.dossier.application.dto.command.UpdateTagCustomizationCommand;
import com.dunewave.dossier.application.dto.result.TagCustomizationResult;
import com.dunewave.dossier.application.mapper.TagMapper;
import com.dunewave.dossier.domain.exception.DuplicateEntityException;
import com.dunewave.dossier.domain.exception.EntityNotFoundException;
import com.dunewave.dossier.domain.model.document.DocumentTag;
import com.dunewave.dossier.domain.model.document.TagCustomization;
import com.dunewave.dossier.domain.model.document.Template;
import com.dunewave.dossier.application.port.in.document.ManageTagCustomizationsUseCase;
import com.dunewave.dossier.domain.port.out.persistence.DocumentTagRepository;
import com.dunewave.dossier.domain.port.out.persistence.TagCustomizationRepository;
import com.dunewave.dossier.domain.port.out.persistence.TemplateRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@Transactional
public class ManageTagCustomizationsUseCaseImpl implements ManageTagCustomizationsUseCase {

    private final TagCustomizationRepository customizationRepository;
    private final TemplateRepository templateRepository;
    private final DocumentTagRepository tagRepository;
    private final TagMapper tagMapper;

    public ManageTagCustomizationsUseCaseImpl(TagCustomizationRepository customizationRepository,
                                               TemplateRepository templateRepository,
                                               DocumentTagRepository tagRepository,
                                               TagMapper tagMapper) {
        this.customizationRepository = customizationRepository;
        this.templateRepository = templateRepository;
        this.tagRepository = tagRepository;
        this.tagMapper = tagMapper;
    }

    @Override
    public TagCustomizationResult create(CreateTagCustomizationCommand command) {
        log.info("Creating tag customization [templateId={}, tagId={}]", command.templateId(), command.tagId());

        Template template = templateRepository.findById(command.templateId())
                .orElseThrow(() -> new EntityNotFoundException("Template", command.templateId()));

        DocumentTag tag = tagRepository.findById(command.tagId())
                .orElseThrow(() -> new EntityNotFoundException("DocumentTag", command.tagId()));

        if (customizationRepository.existsByTemplateIdAndTagId(command.templateId(), command.tagId())) {
            log.warn("Tag customization creation failed - duplicate [templateId={}, tagId={}]", command.templateId(), command.tagId());
            throw new DuplicateEntityException("TagCustomization", "template-tag",
                    command.templateId() + "-" + command.tagId());
        }

        TagCustomization customization = TagCustomization.create(
                template,
                tag,
                command.customValue(),
                command.sortOrder(),
                command.createdBy()
        );

        customization.validate();
        TagCustomization saved = customizationRepository.save(customization);

        log.info("Tag customization created successfully [id={}, templateId={}, tagId={}]", saved.getId(), template.getId(), tag.getId());
        return tagMapper.toCustomizationResult(saved);
    }

    @Override
    public TagCustomizationResult update(Long id, UpdateTagCustomizationCommand command) {
        log.info("Updating tag customization [id={}]", id);

        TagCustomization customization = customizationRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("TagCustomization", id));

        customization.update(
                command.customValue(),
                command.sortOrder(),
                command.updatedBy()
        );

        TagCustomization saved = customizationRepository.save(customization);
        log.info("Tag customization updated successfully [id={}]", saved.getId());
        return tagMapper.toCustomizationResult(saved);
    }

    @Override
    public void delete(Long id) {
        log.info("Deleting tag customization [id={}]", id);

        TagCustomization customization = customizationRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("TagCustomization", id));

        customization.deactivate();
        customizationRepository.save(customization);
        log.info("Tag customization deleted successfully [id={}]", id);
    }

    @Override
    @Transactional(readOnly = true)
    public TagCustomizationResult findById(Long id) {
        log.debug("Finding tag customization by id [id={}]", id);

        TagCustomization customization = customizationRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("TagCustomization", id));

        log.debug("Tag customization found [id={}]", customization.getId());
        return tagMapper.toCustomizationResult(customization);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TagCustomizationResult> findByTemplateId(Long templateId) {
        log.debug("Finding tag customizations by templateId [templateId={}]", templateId);

        List<TagCustomization> customizations = customizationRepository.findByTemplateId(templateId);
        log.debug("Found {} tag customizations for template [templateId={}]", customizations.size(), templateId);
        return tagMapper.toCustomizationResultList(customizations);
    }
}
