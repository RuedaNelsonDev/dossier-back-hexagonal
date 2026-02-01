package com.dunewave.dossier.application.dto.result;

import java.time.LocalDateTime;

public record TemplateResult(
        Long id,
        Long customerId,
        String customerName,
        String name,
        String description,
        String fileName,
        Long fileSize,
        String storageLocation,
        boolean hasFile,
        boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
