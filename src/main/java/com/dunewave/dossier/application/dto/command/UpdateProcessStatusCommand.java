package com.dunewave.dossier.application.dto.command;

public record UpdateProcessStatusCommand(
        String status,
        String errorMessage
) {}
