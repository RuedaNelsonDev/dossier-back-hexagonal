package com.dunewave.dossier.domain.port.out.persistence;

import com.dunewave.dossier.domain.model.document.TagCustomization;

import java.util.List;
import java.util.Optional;

public interface TagCustomizationRepository {

    TagCustomization save(TagCustomization customization);

    Optional<TagCustomization> findById(Long id);

    List<TagCustomization> findByTemplateId(Long templateId);

    boolean existsByTemplateIdAndTagId(Long templateId, Long tagId);

    void delete(TagCustomization customization);
}
