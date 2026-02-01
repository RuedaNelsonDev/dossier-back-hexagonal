package com.dunewave.dossier.application.dto.command;

public record ConfirmUploadCommand(
        String fileName,
        Long fileSize,
        String s3Key,
        String updatedBy
) {}
