package com.dunewave.dossier.domain.exception;

public class InvalidOperationException extends DomainException {

    public InvalidOperationException(String message) {
        super(message);
    }

    public InvalidOperationException(String message, Throwable cause) {
        super(message, cause);
    }
}
