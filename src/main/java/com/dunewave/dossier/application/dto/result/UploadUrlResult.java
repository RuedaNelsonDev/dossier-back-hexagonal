package com.dunewave.dossier.application.dto.result;

public record UploadUrlResult(
        String uploadUrl,
        String s3Key,
        String fileName,
        Long expirationMinutes
) {}
