package com.dunewave.dossier.domain.model.process;

import com.dunewave.dossier.domain.model.common.StorageLocation;
import com.dunewave.dossier.domain.model.customer.Customer;
import com.dunewave.dossier.domain.model.document.Template;
import com.dunewave.dossier.domain.model.user.User;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Objects;

public class DocumentProcess {
    private Long id;
    private Customer customer;
    private Template template;
    private User user;
    private ProcessPayload payload;
    private ProcessStatus status;
    private String errorMessage;
    private String resultPath;
    private String s3Key;
    private StorageLocation storageLocation;
    private LocalDateTime createdAt;
    private LocalDateTime startedAt;
    private LocalDateTime processedAt;
    private Long processingTimeMs;

    public DocumentProcess() {
    }

    public DocumentProcess(Long id, Customer customer, Template template, User user,
                           ProcessPayload payload, ProcessStatus status, String errorMessage,
                           String resultPath, String s3Key, StorageLocation storageLocation,
                           LocalDateTime createdAt, LocalDateTime startedAt,
                           LocalDateTime processedAt, Long processingTimeMs) {
        this.id = id;
        this.customer = customer;
        this.template = template;
        this.user = user;
        this.payload = payload;
        this.status = status;
        this.errorMessage = errorMessage;
        this.resultPath = resultPath;
        this.s3Key = s3Key;
        this.storageLocation = storageLocation;
        this.createdAt = createdAt;
        this.startedAt = startedAt;
        this.processedAt = processedAt;
        this.processingTimeMs = processingTimeMs;
    }

    public static DocumentProcess create(Customer customer, Template template, User user, ProcessPayload payload) {
        return new DocumentProcess(
                null, customer, template, user, payload,
                ProcessStatus.NEW, null, null, null, null,
                LocalDateTime.now(), null, null, null
        );
    }

    public void start() {
        if (this.status != ProcessStatus.NEW) {
            throw new IllegalStateException("Process can only be started when in NEW status");
        }
        this.status = ProcessStatus.PROCESSING;
        this.startedAt = LocalDateTime.now();
    }

    public void complete(String resultKey, StorageLocation location) {
        if (this.status != ProcessStatus.PROCESSING) {
            throw new IllegalStateException("Process can only be completed when in PROCESSING status");
        }
        this.status = ProcessStatus.COMPLETED;
        this.processedAt = LocalDateTime.now();
        this.processingTimeMs = calculateProcessingTime();
        this.storageLocation = location;
        if (location == StorageLocation.S3) {
            this.s3Key = resultKey;
        } else {
            this.resultPath = resultKey;
        }
    }

    public void fail(String errorMessage) {
        this.status = ProcessStatus.FAILED;
        this.errorMessage = errorMessage;
        this.processedAt = LocalDateTime.now();
        if (this.startedAt != null) {
            this.processingTimeMs = calculateProcessingTime();
        }
    }

    private long calculateProcessingTime() {
        if (startedAt == null) {
            return 0;
        }
        LocalDateTime endTime = processedAt != null ? processedAt : LocalDateTime.now();
        return Duration.between(startedAt, endTime).toMillis();
    }

    public boolean isCompleted() {
        return status == ProcessStatus.COMPLETED;
    }

    public boolean isFailed() {
        return status == ProcessStatus.FAILED;
    }

    public boolean isProcessing() {
        return status == ProcessStatus.PROCESSING;
    }

    public boolean isNew() {
        return status == ProcessStatus.NEW;
    }

    public boolean canBeProcessed() {
        return status == ProcessStatus.NEW;
    }

    public String getResultStorageKey() {
        if (storageLocation == StorageLocation.S3) {
            return s3Key;
        }
        return resultPath;
    }

    public void validate() {
        Objects.requireNonNull(customer, "Customer cannot be null");
        Objects.requireNonNull(template, "Template cannot be null");
        Objects.requireNonNull(user, "User cannot be null");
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

    public Template getTemplate() {
        return template;
    }

    public void setTemplate(Template template) {
        this.template = template;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public ProcessPayload getPayload() {
        return payload;
    }

    public void setPayload(ProcessPayload payload) {
        this.payload = payload;
    }

    public ProcessStatus getStatus() {
        return status;
    }

    public void setStatus(ProcessStatus status) {
        this.status = status;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public String getResultPath() {
        return resultPath;
    }

    public void setResultPath(String resultPath) {
        this.resultPath = resultPath;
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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(LocalDateTime startedAt) {
        this.startedAt = startedAt;
    }

    public LocalDateTime getProcessedAt() {
        return processedAt;
    }

    public void setProcessedAt(LocalDateTime processedAt) {
        this.processedAt = processedAt;
    }

    public Long getProcessingTimeMs() {
        return processingTimeMs;
    }

    public void setProcessingTimeMs(Long processingTimeMs) {
        this.processingTimeMs = processingTimeMs;
    }
}
