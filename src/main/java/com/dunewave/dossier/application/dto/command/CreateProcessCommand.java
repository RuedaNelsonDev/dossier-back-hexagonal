package com.dunewave.dossier.application.dto.command;

import java.util.Map;

public record CreateProcessCommand(
        Long customerId,
        Long templateId,
        Long userId,
        Map<String, String> tagOverrides,
        String createdBy
) {}
