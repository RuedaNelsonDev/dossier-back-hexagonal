package com.dunewave.dossier.application.dto.command;

public record UpdateTemplateCommand(
        String name,
        String description,
        String updatedBy
) {}
