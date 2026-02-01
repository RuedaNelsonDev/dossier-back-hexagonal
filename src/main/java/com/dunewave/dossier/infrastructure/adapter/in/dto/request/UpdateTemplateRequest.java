package com.dunewave.dossier.infrastructure.adapter.in.dto.request;

import jakarta.validation.constraints.NotBlank;

public record UpdateTemplateRequest(
        @NotBlank(message = "Name is required")
        String name,

        String description
) {}
