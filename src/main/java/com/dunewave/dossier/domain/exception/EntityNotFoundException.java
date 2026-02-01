package com.dunewave.dossier.domain.exception;

public class EntityNotFoundException extends DomainException {

    private final String entityName;
    private final Object entityId;

    public EntityNotFoundException(String entityName, Object entityId) {
        super(String.format("%s with id '%s' not found", entityName, entityId));
        this.entityName = entityName;
        this.entityId = entityId;
    }

    public EntityNotFoundException(String entityName, String fieldName, Object fieldValue) {
        super(String.format("%s with %s '%s' not found", entityName, fieldName, fieldValue));
        this.entityName = entityName;
        this.entityId = fieldValue;
    }

    public String getEntityName() {
        return entityName;
    }

    public Object getEntityId() {
        return entityId;
    }
}
