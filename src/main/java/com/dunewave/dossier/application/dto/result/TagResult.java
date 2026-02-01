package com.dunewave.dossier.application.dto.result;

import java.time.LocalDateTime;

public record TagResult(
        Long id,
        Long customerId,
        String customerName,
        Short typeId,
        String typeName,
        String tag,
        String value,
        String defaultValue,
        String description,
        boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
