package com.dunewave.dossier.application.dto.command;

public record CreateTagCustomizationCommand(
        Long templateId,
        Long tagId,
        String customValue,
        Integer sortOrder,
        String createdBy
) {}
