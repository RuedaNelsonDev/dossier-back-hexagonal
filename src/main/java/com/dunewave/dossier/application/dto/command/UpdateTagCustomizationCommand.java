package com.dunewave.dossier.application.dto.command;

public record UpdateTagCustomizationCommand(
        String customValue,
        Integer sortOrder,
        String updatedBy
) {}
