package com.dunewave.dossier.infrastructure.adapter.in.dto.request;

import jakarta.validation.constraints.NotNull;

import java.util.Map;

public record CreateProcessRequest(
        @NotNull(message = "Customer ID is required")
        Long customerId,

        @NotNull(message = "Template ID is required")
        Long templateId,

        @NotNull(message = "User ID is required")
        Long userId,

        Map<String, String> tagOverrides
) {}
