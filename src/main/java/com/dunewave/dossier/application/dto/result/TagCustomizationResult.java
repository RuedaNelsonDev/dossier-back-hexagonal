package com.dunewave.dossier.application.dto.result;

import java.time.LocalDateTime;

public record TagCustomizationResult(
        Long id,
        Long templateId,
        String templateName,
        Long tagId,
        String tagName,
        String customValue,
        Integer sortOrder,
        boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
