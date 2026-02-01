package com.dunewave.dossier.application.mapper;

import com.dunewave.dossier.application.dto.result.TagResult;
import com.dunewave.dossier.application.dto.result.TagCustomizationResult;
import com.dunewave.dossier.domain.model.document.DocumentTag;
import com.dunewave.dossier.domain.model.document.TagCustomization;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class TagMapper {

    public TagResult toResult(DocumentTag tag) {
        if (tag == null) {
            return null;
        }

        return new TagResult(
                tag.getId(),
                tag.getCustomer() != null ? tag.getCustomer().getId() : null,
                tag.getCustomer() != null ? tag.getCustomer().getName() : null,
                tag.getType() != null ? tag.getType().getId() : null,
                tag.getType() != null ? tag.getType().name() : null,
                tag.getTag(),
                tag.getValue(),
                tag.getDefaultValue(),
                tag.getDescription(),
                tag.isActive(),
                tag.getAudit() != null ? tag.getAudit().createdAt() : null,
                tag.getAudit() != null ? tag.getAudit().updatedAt() : null
        );
    }

    public List<TagResult> toResultList(List<DocumentTag> tags) {
        if (tags == null) {
            return List.of();
        }
        return tags.stream()
                .map(this::toResult)
                .collect(Collectors.toList());
    }

    public TagCustomizationResult toCustomizationResult(TagCustomization customization) {
        if (customization == null) {
            return null;
        }

        return new TagCustomizationResult(
                customization.getId(),
                customization.getTemplate() != null ? customization.getTemplate().getId() : null,
                customization.getTemplate() != null ? customization.getTemplate().getName() : null,
                customization.getTag() != null ? customization.getTag().getId() : null,
                customization.getTag() != null ? customization.getTag().getTag() : null,
                customization.getCustomValue(),
                customization.getSortOrder(),
                customization.isActive(),
                customization.getAudit() != null ? customization.getAudit().createdAt() : null,
                customization.getAudit() != null ? customization.getAudit().updatedAt() : null
        );
    }

    public List<TagCustomizationResult> toCustomizationResultList(List<TagCustomization> customizations) {
        if (customizations == null) {
            return List.of();
        }
        return customizations.stream()
                .map(this::toCustomizationResult)
                .collect(Collectors.toList());
    }
}
