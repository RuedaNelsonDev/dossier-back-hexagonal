package com.dunewave.dossier.domain.model.document;

import com.dunewave.dossier.domain.model.common.AuditInfo;

import java.util.Objects;

public class TagCustomization {
    private Long id;
    private Template template;
    private DocumentTag tag;
    private String customValue;
    private Integer sortOrder;
    private boolean active;
    private AuditInfo audit;

    public TagCustomization() {
    }

    public TagCustomization(Long id, Template template, DocumentTag tag, String customValue,
                            Integer sortOrder, boolean active, AuditInfo audit) {
        this.id = id;
        this.template = template;
        this.tag = tag;
        this.customValue = customValue;
        this.sortOrder = sortOrder;
        this.active = active;
        this.audit = audit;
    }

    public static TagCustomization create(Template template, DocumentTag tag, String customValue,
                                          Integer sortOrder, String createdBy) {
        return new TagCustomization(null, template, tag, customValue, sortOrder, true,
                AuditInfo.create(createdBy));
    }

    public String getEffectiveValue() {
        if (customValue != null && !customValue.isBlank()) {
            return customValue;
        }
        return tag.getEffectiveValue();
    }

    public void validate() {
        Objects.requireNonNull(template, "Template cannot be null");
        Objects.requireNonNull(tag, "Tag cannot be null");
    }

    public void update(String customValue, Integer sortOrder, String updatedBy) {
        this.customValue = customValue;
        this.sortOrder = sortOrder;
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

    public Template getTemplate() {
        return template;
    }

    public void setTemplate(Template template) {
        this.template = template;
    }

    public DocumentTag getTag() {
        return tag;
    }

    public void setTag(DocumentTag tag) {
        this.tag = tag;
    }

    public String getCustomValue() {
        return customValue;
    }

    public void setCustomValue(String customValue) {
        this.customValue = customValue;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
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
