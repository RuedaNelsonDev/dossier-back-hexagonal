package com.dunewave.dossier.domain.model.common;

import java.time.LocalDateTime;

public record AuditInfo(
        LocalDateTime createdAt,
        String createdBy,
        LocalDateTime updatedAt,
        String updatedBy
) {
    public static AuditInfo create(String createdBy) {
        LocalDateTime now = LocalDateTime.now();
        return new AuditInfo(now, createdBy, now, createdBy);
    }

    public AuditInfo withUpdate(String updatedBy) {
        return new AuditInfo(this.createdAt, this.createdBy, LocalDateTime.now(), updatedBy);
    }
}
