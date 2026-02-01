package com.dunewave.dossier.infrastructure.adapter.in.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ConfirmUploadRequest(
        @NotBlank(message = "File name is required")
        String fileName,

        @NotNull(message = "File size is required")
        Long fileSize,

        @NotBlank(message = "S3 key is required")
        String s3Key
) {}
