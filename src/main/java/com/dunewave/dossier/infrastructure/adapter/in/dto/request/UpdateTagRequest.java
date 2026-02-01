package com.dunewave.dossier.infrastructure.adapter.in.dto.request;

public record UpdateTagRequest(
        String value,
        String defaultValue,
        String description
) {}
