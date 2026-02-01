package com.dunewave.dossier.application.dto.command;

public record UpdateCustomerCommand(
        String name,
        String identification,
        String updatedBy
) {}
