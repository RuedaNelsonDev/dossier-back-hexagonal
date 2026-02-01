package com.dunewave.dossier.application.dto.command;

public record UpdateTagCommand(
        String value,
        String defaultValue,
        String description,
        String updatedBy
) {}
