package com.dunewave.dossier.application.dto.result;

public record ProcessedFileResult(
        Long id,
        Long processId,
        String fileName,
        Long fileSize,
        String contentType,
        String storageLocation,
        Integer pageNumber
) {}
