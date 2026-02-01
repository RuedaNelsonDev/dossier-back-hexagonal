package com.dunewave.dossier.infrastructure.adapter.in.rest;

import com.dunewave.dossier.domain.exception.DomainException;
import com.dunewave.dossier.domain.exception.DuplicateEntityException;
import com.dunewave.dossier.domain.exception.EntityNotFoundException;
import com.dunewave.dossier.domain.exception.InvalidOperationException;
import com.dunewave.dossier.infrastructure.adapter.in.dto.response.ApiResponse;
import com.dunewave.dossier.infrastructure.config.LoggingFilter;
import com.dunewave.dossier.infrastructure.config.MessageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler {

    private final MessageService messageService;

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleEntityNotFound(EntityNotFoundException ex) {
        String correlationId = LoggingFilter.getCorrelationId();
        log.warn("Entity not found [correlationId={}, message={}]", correlationId, ex.getMessage());
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error(ex.getMessage()));
    }

    @ExceptionHandler(DuplicateEntityException.class)
    public ResponseEntity<ApiResponse<Void>> handleDuplicateEntity(DuplicateEntityException ex) {
        String correlationId = LoggingFilter.getCorrelationId();
        log.warn("Duplicate entity [correlationId={}, message={}]", correlationId, ex.getMessage());
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(ApiResponse.error(ex.getMessage()));
    }

    @ExceptionHandler(InvalidOperationException.class)
    public ResponseEntity<ApiResponse<Void>> handleInvalidOperation(InvalidOperationException ex) {
        String correlationId = LoggingFilter.getCorrelationId();
        log.warn("Invalid operation [correlationId={}, message={}]", correlationId, ex.getMessage());
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error(ex.getMessage()));
    }

    @ExceptionHandler(DomainException.class)
    public ResponseEntity<ApiResponse<Void>> handleDomainException(DomainException ex) {
        String correlationId = LoggingFilter.getCorrelationId();
        log.error("Domain exception [correlationId={}, message={}]", correlationId, ex.getMessage(), ex);
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error(ex.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidationException(MethodArgumentNotValidException ex) {
        String correlationId = LoggingFilter.getCorrelationId();
        String errors = ex.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(", "));

        log.warn("Validation error [correlationId={}, errors={}]", correlationId, errors);
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error(errors, messageService.getMessage("error.validation")));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse<Void>> handleIllegalArgument(IllegalArgumentException ex) {
        String correlationId = LoggingFilter.getCorrelationId();
        log.warn("Illegal argument [correlationId={}, message={}]", correlationId, ex.getMessage());
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error(ex.getMessage(), messageService.getMessage("error.invalid.argument")));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleGenericException(Exception ex) {
        String correlationId = LoggingFilter.getCorrelationId();
        log.error("Unexpected error [correlationId={}, type={}, message={}]",
                correlationId, ex.getClass().getSimpleName(), ex.getMessage(), ex);
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error(
                        messageService.getMessage("error.unexpected"),
                        messageService.getMessage("error.internal")));
    }
}
