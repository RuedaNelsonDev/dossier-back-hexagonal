package com.dunewave.dossier.infrastructure.adapter.out.persistence.adapter;

import com.dunewave.dossier.domain.model.document.TagCustomization;
import com.dunewave.dossier.domain.port.out.persistence.TagCustomizationRepository;
import com.dunewave.dossier.infrastructure.adapter.out.persistence.entity.DocumentTagJpaEntity;
import com.dunewave.dossier.infrastructure.adapter.out.persistence.entity.TagCustomizationJpaEntity;
import com.dunewave.dossier.infrastructure.adapter.out.persistence.entity.TemplateJpaEntity;
import com.dunewave.dossier.infrastructure.adapter.out.persistence.mapper.JpaEntityMapper;
import com.dunewave.dossier.infrastructure.adapter.out.persistence.repository.DocumentTagJpaRepository;
import com.dunewave.dossier.infrastructure.adapter.out.persistence.repository.TagCustomizationJpaRepository;
import com.dunewave.dossier.infrastructure.adapter.out.persistence.repository.TemplateJpaRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Component
public class TagCustomizationRepositoryAdapter implements TagCustomizationRepository {

    private final TagCustomizationJpaRepository jpaRepository;
    private final TemplateJpaRepository templateJpaRepository;
    private final DocumentTagJpaRepository tagJpaRepository;
    private final JpaEntityMapper mapper;

    public TagCustomizationRepositoryAdapter(TagCustomizationJpaRepository jpaRepository,
                                              TemplateJpaRepository templateJpaRepository,
                                              DocumentTagJpaRepository tagJpaRepository,
                                              JpaEntityMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.templateJpaRepository = templateJpaRepository;
        this.tagJpaRepository = tagJpaRepository;
        this.mapper = mapper;
    }

    @Override
    public TagCustomization save(TagCustomization customization) {
        log.debug("Saving tag customization to database [id={}, templateId={}, tagId={}]",
                customization.getId(), customization.getTemplate().getId(), customization.getTag().getId());

        TemplateJpaEntity templateEntity = templateJpaRepository
                .findById(customization.getTemplate().getId())
                .orElseThrow(() -> new IllegalStateException("Template not found"));

        DocumentTagJpaEntity tagEntity = tagJpaRepository
                .findById(customization.getTag().getId())
                .orElseThrow(() -> new IllegalStateException("Tag not found"));

        TagCustomizationJpaEntity entity = mapper.toEntity(customization, templateEntity, tagEntity);
        TagCustomizationJpaEntity saved = jpaRepository.save(entity);
        log.debug("Tag customization saved [id={}, generatedId={}]", customization.getId(), saved.getId());
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<TagCustomization> findById(Long id) {
        log.debug("Finding tag customization by id [id={}]", id);
        Optional<TagCustomization> result = jpaRepository.findById(id).map(mapper::toDomain);
        log.debug("Tag customization findById result [id={}, found={}]", id, result.isPresent());
        return result;
    }

    @Override
    public List<TagCustomization> findByTemplateId(Long templateId) {
        log.debug("Finding tag customizations by templateId [templateId={}]", templateId);
        List<TagCustomization> customizations = jpaRepository.findByTemplateIdAndActiveTrue(templateId).stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
        log.debug("Found {} tag customizations for template [templateId={}]", customizations.size(), templateId);
        return customizations;
    }

    @Override
    public boolean existsByTemplateIdAndTagId(Long templateId, Long tagId) {
        log.debug("Checking if tag customization exists [templateId={}, tagId={}]", templateId, tagId);
        boolean exists = jpaRepository.existsByTemplateIdAndTagId(templateId, tagId);
        log.debug("Tag customization exists check [templateId={}, tagId={}, exists={}]", templateId, tagId, exists);
        return exists;
    }

    @Override
    public void delete(TagCustomization customization) {
        log.debug("Deleting tag customization [id={}]", customization.getId());
        jpaRepository.deleteById(customization.getId());
        log.debug("Tag customization deleted [id={}]", customization.getId());
    }
}
