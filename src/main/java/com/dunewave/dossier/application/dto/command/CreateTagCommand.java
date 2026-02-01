package com.dunewave.dossier.application.dto.command;

public record CreateTagCommand(
        Long customerId,
        Short typeId,
        String tag,
        String value,
        String defaultValue,
        String description,
        String createdBy
) {}
