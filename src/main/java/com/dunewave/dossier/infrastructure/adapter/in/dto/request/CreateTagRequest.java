package com.dunewave.dossier.infrastructure.adapter.in.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateTagRequest(
        @NotNull(message = "Customer ID is required")
        Long customerId,

        @NotNull(message = "Type ID is required")
        Short typeId,

        @NotBlank(message = "Tag is required")
        String tag,

        String value,

        String defaultValue,

        String description
) {}
