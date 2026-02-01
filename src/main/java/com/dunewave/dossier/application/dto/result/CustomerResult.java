package com.dunewave.dossier.application.dto.result;

import java.time.LocalDateTime;

public record CustomerResult(
        Long id,
        String name,
        String identification,
        boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
