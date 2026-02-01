package com.dunewave.dossier.domain.model.process;

import com.dunewave.dossier.domain.model.common.AuditInfo;
import com.dunewave.dossier.domain.model.common.StorageLocation;

public class ProcessedFile {
    private Long id;
    private DocumentProcess process;
    private String fileName;
    private Long fileSize;
    private String contentType;
    private String s3Key;
    private String localPath;
    private StorageLocation storageLocation;
    private Integer pageNumber;
    private AuditInfo audit;

    public ProcessedFile() {
    }

    public ProcessedFile(Long id, DocumentProcess process, String fileName, Long fileSize,
                         String contentType, String s3Key, String localPath,
                         StorageLocation storageLocation, Integer pageNumber, AuditInfo audit) {
        this.id = id;
        this.process = process;
        this.fileName = fileName;
        this.fileSize = fileSize;
        this.contentType = contentType;
        this.s3Key = s3Key;
        this.localPath = localPath;
        this.storageLocation = storageLocation;
        this.pageNumber = pageNumber;
        this.audit = audit;
    }

    public static ProcessedFile create(DocumentProcess process, String fileName, Long fileSize,
                                       String contentType, String s3Key, String localPath,
                                       StorageLocation storageLocation, Integer pageNumber, String createdBy) {
        return new ProcessedFile(null, process, fileName, fileSize, contentType, s3Key, localPath,
                storageLocation, pageNumber, AuditInfo.create(createdBy));
    }

    public boolean isStoredInS3() {
        return storageLocation == StorageLocation.S3 && s3Key != null && !s3Key.isBlank();
    }

    public boolean isStoredLocally() {
        return storageLocation == StorageLocation.LOCAL && localPath != null && !localPath.isBlank();
    }

    public String getStorageKey() {
        return isStoredInS3() ? s3Key : localPath;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public DocumentProcess getProcess() {
        return process;
    }

    public void setProcess(DocumentProcess process) {
        this.process = process;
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

    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    public String getS3Key() {
        return s3Key;
    }

    public void setS3Key(String s3Key) {
        this.s3Key = s3Key;
    }

    public String getLocalPath() {
        return localPath;
    }

    public void setLocalPath(String localPath) {
        this.localPath = localPath;
    }

    public StorageLocation getStorageLocation() {
        return storageLocation;
    }

    public void setStorageLocation(StorageLocation storageLocation) {
        this.storageLocation = storageLocation;
    }

    public Integer getPageNumber() {
        return pageNumber;
    }

    public void setPageNumber(Integer pageNumber) {
        this.pageNumber = pageNumber;
    }

    public AuditInfo getAudit() {
        return audit;
    }

    public void setAudit(AuditInfo audit) {
        this.audit = audit;
    }
}
