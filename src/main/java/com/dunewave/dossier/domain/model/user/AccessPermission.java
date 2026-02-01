package com.dunewave.dossier.domain.model.user;

import com.dunewave.dossier.domain.model.common.AuditInfo;
import com.dunewave.dossier.domain.model.customer.Customer;

public class AccessPermission {
    private Long id;
    private Customer customer;
    private String code;
    private String name;
    private String description;
    private boolean active;
    private AuditInfo audit;

    public AccessPermission() {
    }

    public AccessPermission(Long id, Customer customer, String code, String name, String description, boolean active, AuditInfo audit) {
        this.id = id;
        this.customer = customer;
        this.code = code;
        this.name = name;
        this.description = description;
        this.active = active;
        this.audit = audit;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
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
