package com.dunewave.dossier.application.dto.result;

import com.dunewave.dossier.domain.model.common.StorageLocation;

public record ProcessingResult(
        boolean success,
        String fileName,
        long fileSize,
        String storageKey,
        StorageLocation storageLocation,
        String errorMessage
) {
    public static ProcessingResult success(String fileName, long fileSize,
                                           String storageKey, StorageLocation location) {
        return new ProcessingResult(true, fileName, fileSize, storageKey, location, null);
    }

    public static ProcessingResult failure(String errorMessage) {
        return new ProcessingResult(false, null, 0, null, null, errorMessage);
    }
}
