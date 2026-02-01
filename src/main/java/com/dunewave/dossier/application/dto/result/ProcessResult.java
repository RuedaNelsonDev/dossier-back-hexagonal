package com.dunewave.dossier.application.dto.result;

import java.time.LocalDateTime;

public record ProcessResult(
        Long id,
        Long customerId,
        String customerName,
        Long templateId,
        String templateName,
        Long userId,
        String userName,
        String status,
        String errorMessage,
        String storageLocation,
        LocalDateTime createdAt,
        LocalDateTime startedAt,
        LocalDateTime processedAt,
        Long processingTimeMs
) {}
