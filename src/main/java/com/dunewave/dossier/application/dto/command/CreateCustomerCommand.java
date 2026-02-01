package com.dunewave.dossier.application.dto.command;

public record CreateCustomerCommand(
        String name,
        String identification,
        String createdBy
) {}
