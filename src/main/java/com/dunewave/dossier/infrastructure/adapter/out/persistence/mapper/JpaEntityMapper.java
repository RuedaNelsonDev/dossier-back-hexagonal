package com.dunewave.dossier.infrastructure.adapter.out.persistence.mapper;

import com.dunewave.dossier.domain.model.common.AuditInfo;
import com.dunewave.dossier.domain.model.common.StorageLocation;
import com.dunewave.dossier.domain.model.customer.Customer;
import com.dunewave.dossier.domain.model.document.DocumentTag;
import com.dunewave.dossier.domain.model.document.TagCustomization;
import com.dunewave.dossier.domain.model.document.TagType;
import com.dunewave.dossier.domain.model.document.Template;
import com.dunewave.dossier.domain.model.process.DocumentProcess;
import com.dunewave.dossier.domain.model.process.ProcessPayload;
import com.dunewave.dossier.domain.model.process.ProcessStatus;
import com.dunewave.dossier.domain.model.process.ProcessedFile;
import com.dunewave.dossier.domain.model.user.Role;
import com.dunewave.dossier.domain.model.user.User;
import com.dunewave.dossier.infrastructure.adapter.out.persistence.entity.*;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

@Component
public class JpaEntityMapper {

    private final ObjectMapper objectMapper;

    public JpaEntityMapper(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    // Customer mappings
    public Customer toDomain(CustomerJpaEntity entity) {
        if (entity == null) return null;

        return new Customer(
                entity.getId(),
                entity.getName(),
                entity.getIdentification(),
                entity.isActive(),
                new AuditInfo(
                        entity.getCreatedAt(),
                        entity.getCreatedBy(),
                        entity.getUpdatedAt(),
                        entity.getUpdatedBy()
                )
        );
    }

    public CustomerJpaEntity toEntity(Customer domain) {
        if (domain == null) return null;

        CustomerJpaEntity entity = new CustomerJpaEntity();
        entity.setId(domain.getId());
        entity.setName(domain.getName());
        entity.setIdentification(domain.getIdentification());
        entity.setActive(domain.isActive());
        if (domain.getAudit() != null) {
            entity.setCreatedAt(domain.getAudit().createdAt());
            entity.setCreatedBy(domain.getAudit().createdBy());
            entity.setUpdatedAt(domain.getAudit().updatedAt());
            entity.setUpdatedBy(domain.getAudit().updatedBy());
        }
        return entity;
    }

    // Role mappings
    public Role toDomain(RoleJpaEntity entity) {
        if (entity == null) return null;

        return new Role(
                entity.getId(),
                toDomain(entity.getCustomer()),
                entity.getName(),
                entity.getDescription(),
                entity.isActive(),
                new AuditInfo(
                        entity.getCreatedAt(),
                        entity.getCreatedBy(),
                        entity.getUpdatedAt(),
                        entity.getUpdatedBy()
                )
        );
    }

    // User mappings
    public User toDomain(UserJpaEntity entity) {
        if (entity == null) return null;

        return new User(
                entity.getId(),
                toDomain(entity.getCustomer()),
                toDomain(entity.getRole()),
                entity.getUsername(),
                entity.getEmail(),
                entity.getFirstName(),
                entity.getLastName(),
                entity.isActive(),
                new AuditInfo(
                        entity.getCreatedAt(),
                        entity.getCreatedBy(),
                        entity.getUpdatedAt(),
                        entity.getUpdatedBy()
                )
        );
    }

    // Template mappings
    public Template toDomain(TemplateJpaEntity entity) {
        if (entity == null) return null;

        StorageLocation location = null;
        if (entity.getStorageLocation() != null) {
            location = StorageLocation.valueOf(entity.getStorageLocation());
        }

        return new Template(
                entity.getId(),
                toDomain(entity.getCustomer()),
                entity.getName(),
                entity.getDescription(),
                entity.getFileName(),
                entity.getFileSize(),
                entity.getS3Key(),
                location,
                entity.isActive(),
                new AuditInfo(
                        entity.getCreatedAt(),
                        entity.getCreatedBy(),
                        entity.getUpdatedAt(),
                        entity.getUpdatedBy()
                )
        );
    }

    public TemplateJpaEntity toEntity(Template domain, CustomerJpaEntity customerEntity) {
        if (domain == null) return null;

        TemplateJpaEntity entity = new TemplateJpaEntity();
        entity.setId(domain.getId());
        entity.setCustomer(customerEntity);
        entity.setName(domain.getName());
        entity.setDescription(domain.getDescription());
        entity.setFileName(domain.getFileName());
        entity.setFileSize(domain.getFileSize());
        entity.setS3Key(domain.getS3Key());
        entity.setStorageLocation(domain.getStorageLocation() != null ?
                domain.getStorageLocation().name() : null);
        entity.setActive(domain.isActive());
        if (domain.getAudit() != null) {
            entity.setCreatedAt(domain.getAudit().createdAt());
            entity.setCreatedBy(domain.getAudit().createdBy());
            entity.setUpdatedAt(domain.getAudit().updatedAt());
            entity.setUpdatedBy(domain.getAudit().updatedBy());
        }
        return entity;
    }

    // DocumentTag mappings
    public DocumentTag toDomain(DocumentTagJpaEntity entity) {
        if (entity == null) return null;

        return new DocumentTag(
                entity.getId(),
                toDomain(entity.getCustomer()),
                TagType.fromId(entity.getTypeId()),
                entity.getTag(),
                entity.getValue(),
                entity.getDefaultValue(),
                entity.getDescription(),
                entity.isActive(),
                new AuditInfo(
                        entity.getCreatedAt(),
                        entity.getCreatedBy(),
                        entity.getUpdatedAt(),
                        entity.getUpdatedBy()
                )
        );
    }

    public DocumentTagJpaEntity toEntity(DocumentTag domain, CustomerJpaEntity customerEntity) {
        if (domain == null) return null;

        DocumentTagJpaEntity entity = new DocumentTagJpaEntity();
        entity.setId(domain.getId());
        entity.setCustomer(customerEntity);
        entity.setTypeId(domain.getType().getId());
        entity.setTag(domain.getTag());
        entity.setValue(domain.getValue());
        entity.setDefaultValue(domain.getDefaultValue());
        entity.setDescription(domain.getDescription());
        entity.setActive(domain.isActive());
        if (domain.getAudit() != null) {
            entity.setCreatedAt(domain.getAudit().createdAt());
            entity.setCreatedBy(domain.getAudit().createdBy());
            entity.setUpdatedAt(domain.getAudit().updatedAt());
            entity.setUpdatedBy(domain.getAudit().updatedBy());
        }
        return entity;
    }

    // TagCustomization mappings
    public TagCustomization toDomain(TagCustomizationJpaEntity entity) {
        if (entity == null) return null;

        return new TagCustomization(
                entity.getId(),
                toDomain(entity.getTemplate()),
                toDomain(entity.getTag()),
                entity.getCustomValue(),
                entity.getSortOrder(),
                entity.isActive(),
                new AuditInfo(
                        entity.getCreatedAt(),
                        entity.getCreatedBy(),
                        entity.getUpdatedAt(),
                        entity.getUpdatedBy()
                )
        );
    }

    public TagCustomizationJpaEntity toEntity(TagCustomization domain,
                                               TemplateJpaEntity templateEntity,
                                               DocumentTagJpaEntity tagEntity) {
        if (domain == null) return null;

        TagCustomizationJpaEntity entity = new TagCustomizationJpaEntity();
        entity.setId(domain.getId());
        entity.setTemplate(templateEntity);
        entity.setTag(tagEntity);
        entity.setCustomValue(domain.getCustomValue());
        entity.setSortOrder(domain.getSortOrder());
        entity.setActive(domain.isActive());
        if (domain.getAudit() != null) {
            entity.setCreatedAt(domain.getAudit().createdAt());
            entity.setCreatedBy(domain.getAudit().createdBy());
            entity.setUpdatedAt(domain.getAudit().updatedAt());
            entity.setUpdatedBy(domain.getAudit().updatedBy());
        }
        return entity;
    }

    // DocumentProcess mappings
    public DocumentProcess toDomain(DocumentProcessJpaEntity entity) {
        if (entity == null) return null;

        ProcessPayload payload = null;
        if (entity.getPayload() != null) {
            try {
                payload = objectMapper.readValue(entity.getPayload(), ProcessPayload.class);
            } catch (JsonProcessingException e) {
                payload = new ProcessPayload();
            }
        }

        StorageLocation location = null;
        if (entity.getStorageLocation() != null) {
            location = StorageLocation.valueOf(entity.getStorageLocation());
        }

        return new DocumentProcess(
                entity.getId(),
                toDomain(entity.getCustomer()),
                toDomain(entity.getTemplate()),
                toDomain(entity.getUser()),
                payload,
                ProcessStatus.valueOf(entity.getStatus()),
                entity.getErrorMessage(),
                entity.getResultPath(),
                entity.getS3Key(),
                location,
                entity.getCreatedAt(),
                entity.getStartedAt(),
                entity.getProcessedAt(),
                entity.getProcessingTimeMs()
        );
    }

    public DocumentProcessJpaEntity toEntity(DocumentProcess domain,
                                              CustomerJpaEntity customerEntity,
                                              TemplateJpaEntity templateEntity,
                                              UserJpaEntity userEntity) {
        if (domain == null) return null;

        DocumentProcessJpaEntity entity = new DocumentProcessJpaEntity();
        entity.setId(domain.getId());
        entity.setCustomer(customerEntity);
        entity.setTemplate(templateEntity);
        entity.setUser(userEntity);

        if (domain.getPayload() != null) {
            try {
                entity.setPayload(objectMapper.writeValueAsString(domain.getPayload()));
            } catch (JsonProcessingException e) {
                entity.setPayload("{}");
            }
        }

        entity.setStatus(domain.getStatus().name());
        entity.setErrorMessage(domain.getErrorMessage());
        entity.setResultPath(domain.getResultPath());
        entity.setS3Key(domain.getS3Key());
        entity.setStorageLocation(domain.getStorageLocation() != null ?
                domain.getStorageLocation().name() : null);
        entity.setCreatedAt(domain.getCreatedAt());
        entity.setStartedAt(domain.getStartedAt());
        entity.setProcessedAt(domain.getProcessedAt());
        entity.setProcessingTimeMs(domain.getProcessingTimeMs());

        return entity;
    }

    // ProcessedFile mappings
    public ProcessedFile toDomain(ProcessedFileJpaEntity entity, DocumentProcess process) {
        if (entity == null) return null;

        StorageLocation location = null;
        if (entity.getStorageLocation() != null) {
            location = StorageLocation.valueOf(entity.getStorageLocation());
        }

        return new ProcessedFile(
                entity.getId(),
                process,
                entity.getFileName(),
                entity.getFileSize(),
                entity.getContentType(),
                entity.getS3Key(),
                entity.getLocalPath(),
                location,
                entity.getPageNumber(),
                new AuditInfo(
                        entity.getCreatedAt(),
                        entity.getCreatedBy(),
                        entity.getUpdatedAt(),
                        entity.getUpdatedBy()
                )
        );
    }

    public ProcessedFileJpaEntity toEntity(ProcessedFile domain, DocumentProcessJpaEntity processEntity) {
        if (domain == null) return null;

        ProcessedFileJpaEntity entity = new ProcessedFileJpaEntity();
        entity.setId(domain.getId());
        entity.setProcess(processEntity);
        entity.setFileName(domain.getFileName());
        entity.setFileSize(domain.getFileSize());
        entity.setContentType(domain.getContentType());
        entity.setS3Key(domain.getS3Key());
        entity.setLocalPath(domain.getLocalPath());
        entity.setStorageLocation(domain.getStorageLocation() != null ?
                domain.getStorageLocation().name() : null);
        entity.setPageNumber(domain.getPageNumber());
        if (domain.getAudit() != null) {
            entity.setCreatedAt(domain.getAudit().createdAt());
            entity.setCreatedBy(domain.getAudit().createdBy());
            entity.setUpdatedAt(domain.getAudit().updatedAt());
            entity.setUpdatedBy(domain.getAudit().updatedBy());
        }
        return entity;
    }
}
