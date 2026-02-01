package com.dunewave.dossier.infrastructure.adapter.in.dto.request;

import jakarta.validation.constraints.NotNull;

public record CreateTagCustomizationRequest(
        @NotNull(message = "Template ID is required")
        Long templateId,

        @NotNull(message = "Tag ID is required")
        Long tagId,

        String customValue,

        Integer sortOrder
) {}
