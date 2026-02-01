package com.dunewave.dossier.domain.model.document;

import com.dunewave.dossier.domain.model.common.AuditInfo;
import com.dunewave.dossier.domain.model.common.StorageLocation;
import com.dunewave.dossier.domain.model.customer.Customer;

import java.util.Objects;

public class Template {
    private Long id;
    private Customer customer;
    private String name;
    private String description;
    private String fileName;
    private Long fileSize;
    private String s3Key;
    private StorageLocation storageLocation;
    private boolean active;
    private AuditInfo audit;

    public Template() {
    }

    public Template(Long id, Customer customer, String name, String description, String fileName,
                    Long fileSize, String s3Key, StorageLocation storageLocation, boolean active, AuditInfo audit) {
        this.id = id;
        this.customer = customer;
        this.name = name;
        this.description = description;
        this.fileName = fileName;
        this.fileSize = fileSize;
        this.s3Key = s3Key;
        this.storageLocation = storageLocation;
        this.active = active;
        this.audit = audit;
    }

    public static Template create(Customer customer, String name, String description, String createdBy) {
        return new Template(null, customer, name, description, null, null, null, null, true,
                AuditInfo.create(createdBy));
    }

    public boolean hasFile() {
        return fileName != null && !fileName.isBlank();
    }

    public boolean isStoredInS3() {
        return s3Key != null && !s3Key.isBlank();
    }

    public boolean isStoredLocally() {
        return storageLocation == StorageLocation.LOCAL && hasFile();
    }

    public void validate() {
        Objects.requireNonNull(customer, "Customer cannot be null");
        Objects.requireNonNull(name, "Template name cannot be null");
        if (name.isBlank()) {
            throw new IllegalArgumentException("Template name cannot be blank");
        }
    }

    public void update(String name, String description, String updatedBy) {
        this.name = name;
        this.description = description;
        this.audit = this.audit.withUpdate(updatedBy);
    }

    public void setFileInfo(String fileName, Long fileSize, String s3Key, StorageLocation storageLocation) {
        this.fileName = fileName;
        this.fileSize = fileSize;
        this.s3Key = s3Key;
        this.storageLocation = storageLocation;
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

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public Long getFileSize() {
        return fileSize;
    }

    public void setFileSize(Long fileSize) {
        this.fileSize = fileSize;
    }

    public String getS3Key() {
        return s3Key;
    }

    public void setS3Key(String s3Key) {
        this.s3Key = s3Key;
    }

    public StorageLocation getStorageLocation() {
        return storageLocation;
    }

    public void setStorageLocation(StorageLocation storageLocation) {
        this.storageLocation = storageLocation;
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
