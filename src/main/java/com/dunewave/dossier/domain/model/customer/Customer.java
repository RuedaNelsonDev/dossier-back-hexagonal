package com.dunewave.dossier.domain.model.customer;

import com.dunewave.dossier.domain.model.common.AuditInfo;

import java.util.Objects;

public class Customer {
    private Long id;
    private String name;
    private String identification;
    private boolean active;
    private AuditInfo audit;

    public Customer() {
    }

    public Customer(Long id, String name, String identification, boolean active, AuditInfo audit) {
        this.id = id;
        this.name = name;
        this.identification = identification;
        this.active = active;
        this.audit = audit;
    }

    public static Customer create(String name, String identification, String createdBy) {
        return new Customer(null, name, identification, true, AuditInfo.create(createdBy));
    }

    public void validate() {
        Objects.requireNonNull(name, "Customer name cannot be null");
        if (name.isBlank()) {
            throw new IllegalArgumentException("Customer name cannot be blank");
        }
    }

    public void deactivate() {
        this.active = false;
    }

    public void activate() {
        this.active = true;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getIdentification() {
        return identification;
    }

    public void setIdentification(String identification) {
        this.identification = identification;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public AuditInfo getAudit() {
        return audit;
    }

    public void setAudit(AuditInfo audit) {
        this.audit = audit;
    }
}
