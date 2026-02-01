package com.dunewave.dossier.infrastructure.adapter.in.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateTemplateRequest(
        @NotNull(message = "Customer ID is required")
        Long customerId,

        @NotBlank(message = "Name is required")
        String name,

        String description
) {}
