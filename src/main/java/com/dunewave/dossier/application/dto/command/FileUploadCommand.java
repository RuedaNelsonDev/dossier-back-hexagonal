package com.dunewave.dossier.application.dto.command;

public record FileUploadCommand(
        String fileName,
        String contentType,
        Long fileSize
) {}
