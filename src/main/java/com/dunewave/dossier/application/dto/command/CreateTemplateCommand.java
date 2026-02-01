package com.dunewave.dossier.application.dto.command;

public record CreateTemplateCommand(
        Long customerId,
        String name,
        String description,
        String createdBy
) {}
