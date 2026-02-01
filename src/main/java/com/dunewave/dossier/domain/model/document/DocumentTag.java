package com.dunewave.dossier.domain.model.document;

import com.dunewave.dossier.domain.model.common.AuditInfo;
import com.dunewave.dossier.domain.model.customer.Customer;

import java.util.Objects;

public class DocumentTag {
    private Long id;
    private Customer customer;
    private TagType type;
    private String tag;
    private String value;
    private String defaultValue;
    private String description;
    private boolean active;
    private AuditInfo audit;

    public DocumentTag() {
    }

    public DocumentTag(Long id, Customer customer, TagType type, String tag, String value,
                       String defaultValue, String description, boolean active, AuditInfo audit) {
        this.id = id;
        this.customer = customer;
        this.type = type;
        this.tag = tag;
        this.value = value;
        this.defaultValue = defaultValue;
        this.description = description;
        this.active = active;
        this.audit = audit;
    }

    public static DocumentTag create(Customer customer, TagType type, String tag,
                                     String value, String defaultValue, String description, String createdBy) {
        return new DocumentTag(null, customer, type, tag, value, defaultValue, description, true,
                AuditInfo.create(createdBy));
    }

    public boolean requiresExternalResolution() {
        return type.requiresNats();
    }

    public String getEffectiveValue() {
        return value != null && !value.isBlank() ? value : defaultValue;
    }

    public boolean isFileType() {
        return type.isFileType();
    }

    public void validate() {
        Objects.requireNonNull(customer, "Customer cannot be null");
        Objects.requireNonNull(type, "Tag type cannot be null");
        Objects.requireNonNull(tag, "Tag cannot be null");
        if (tag.isBlank()) {
            throw new IllegalArgumentException("Tag cannot be blank");
        }
    }

    public void update(String value, String defaultValue, String description, String updatedBy) {
        this.value = value;
        this.defaultValue = defaultValue;
        this.description = description;
        this.audit = this.audit.withUpdate(updatedBy);
    }

    public void deactivate() {
        this.active = false;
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

    public TagType getType() {
        return type;
    }

    public void setType(TagType type) {
        this.type = type;
    }

    public String getTag() {
        return tag;
    }

    public void setTag(String tag) {
        this.tag = tag;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public String getDefaultValue() {
        return defaultValue;
    }

    public void setDefaultValue(String defaultValue) {
        this.defaultValue = defaultValue;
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
