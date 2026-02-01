package com.dunewave.dossier.application.mapper;

import com.dunewave.dossier.application.dto.result.TemplateResult;
import com.dunewave.dossier.domain.model.document.Template;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class TemplateMapper {

    public TemplateResult toResult(Template template) {
        if (template == null) {
            return null;
        }

        return new TemplateResult(
                template.getId(),
                template.getCustomer() != null ? template.getCustomer().getId() : null,
                template.getCustomer() != null ? template.getCustomer().getName() : null,
                template.getName(),
                template.getDescription(),
                template.getFileName(),
                template.getFileSize(),
                template.getStorageLocation() != null ? template.getStorageLocation().name() : null,
                template.hasFile(),
                template.isActive(),
                template.getAudit() != null ? template.getAudit().createdAt() : null,
                template.getAudit() != null ? template.getAudit().updatedAt() : null
        );
    }

    public List<TemplateResult> toResultList(List<Template> templates) {
        if (templates == null) {
            return List.of();
        }
        return templates.stream()
                .map(this::toResult)
                .collect(Collectors.toList());
    }
}
