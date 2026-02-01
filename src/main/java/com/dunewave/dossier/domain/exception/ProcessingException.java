package com.dunewave.dossier.domain.exception;

public class ProcessingException extends DomainException {

    private final Long processId;

    public ProcessingException(String message) {
        super(message);
        this.processId = null;
    }

    public ProcessingException(String message, Long processId) {
        super(message);
        this.processId = processId;
    }

    public ProcessingException(String message, Throwable cause) {
        super(message, cause);
        this.processId = null;
    }

    public ProcessingException(String message, Long processId, Throwable cause) {
        super(message, cause);
        this.processId = processId;
    }

    public Long getProcessId() {
        return processId;
    }
}
