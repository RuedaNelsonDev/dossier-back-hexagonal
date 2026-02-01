package com.dunewave.dossier.infrastructure.adapter.in.dto.request;

public record UpdateTagCustomizationRequest(
        String customValue,
        Integer sortOrder
) {}
