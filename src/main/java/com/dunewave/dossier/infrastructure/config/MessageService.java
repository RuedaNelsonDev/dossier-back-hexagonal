package com.dunewave.dossier.infrastructure.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;

import java.util.Locale;

/**
 * Servicio para obtener mensajes traducidos según el locale actual.
 *
 * Uso:
 * <pre>
 * messageService.getMessage("customer.created");
 * messageService.getMessage("customer.not.found", customerId);
 * messageService.getMessage("error.entity.not.found", "Customer", customerId);
 * </pre>
 */
@Service
@RequiredArgsConstructor
public class MessageService {

    private final MessageSource messageSource;

    /**
     * Obtiene un mensaje traducido sin parámetros.
     *
     * @param code Clave del mensaje (ej: "customer.created")
     * @return Mensaje traducido
     */
    public String getMessage(String code) {
        return getMessage(code, (Object[]) null);
    }

    /**
     * Obtiene un mensaje traducido con parámetros.
     *
     * @param code Clave del mensaje (ej: "customer.not.found")
     * @param args Argumentos para reemplazar en el mensaje
     * @return Mensaje traducido con parámetros reemplazados
     */
    public String getMessage(String code, Object... args) {
        return messageSource.getMessage(code, args, getLocale());
    }

    /**
     * Obtiene un mensaje traducido para un locale específico.
     *
     * @param code   Clave del mensaje
     * @param locale Locale específico
     * @param args   Argumentos para reemplazar
     * @return Mensaje traducido
     */
    public String getMessage(String code, Locale locale, Object... args) {
        return messageSource.getMessage(code, args, locale);
    }

    /**
     * Obtiene un mensaje con valor por defecto si no existe.
     *
     * @param code           Clave del mensaje
     * @param defaultMessage Mensaje por defecto si la clave no existe
     * @param args           Argumentos para reemplazar
     * @return Mensaje traducido o valor por defecto
     */
    public String getMessageOrDefault(String code, String defaultMessage, Object... args) {
        return messageSource.getMessage(code, args, defaultMessage, getLocale());
    }

    /**
     * Obtiene el locale actual del contexto.
     *
     * @return Locale actual (español por defecto)
     */
    public Locale getLocale() {
        return LocaleContextHolder.getLocale();
    }

    // =====================================================
    // MENSAJES DE ENTIDADES - Métodos de conveniencia
    // =====================================================

    /**
     * Mensaje de entidad no encontrada.
     */
    public String entityNotFound(String entityName, Object id) {
        return getMessage("error.entity.not.found", entityName, id);
    }

    /**
     * Mensaje de entidad duplicada.
     */
    public String entityDuplicate(String entityName, String field, Object value) {
        return getMessage("error.entity.duplicate", entityName, field, value);
    }

    /**
     * Mensaje de operación inválida.
     */
    public String invalidOperation(String reason) {
        return getMessage("error.entity.invalid.operation", reason);
    }

    /**
     * Mensaje de error de dominio.
     */
    public String domainException(String message) {
        return getMessage("error.domain.exception", message);
    }

    /**
     * Mensaje de error de procesamiento.
     */
    public String processingError(String message) {
        return getMessage("error.processing", message);
    }

    // =====================================================
    // MENSAJES DE CUSTOMER
    // =====================================================

    public String customerCreated() {
        return getMessage("customer.created");
    }

    public String customerUpdated() {
        return getMessage("customer.updated");
    }

    public String customerDeleted() {
        return getMessage("customer.deleted");
    }

    public String customerNotFound(Object id) {
        return getMessage("customer.not.found", id);
    }

    public String customerDuplicateIdentification(String identification) {
        return getMessage("customer.duplicate.identification", identification);
    }

    // =====================================================
    // MENSAJES DE TAG
    // =====================================================

    public String tagCreated() {
        return getMessage("tag.created");
    }

    public String tagUpdated() {
        return getMessage("tag.updated");
    }

    public String tagDeleted() {
        return getMessage("tag.deleted");
    }

    public String tagNotFound(Object id) {
        return getMessage("tag.not.found", id);
    }

    public String tagDuplicate(String name) {
        return getMessage("tag.duplicate", name);
    }

    // =====================================================
    // MENSAJES DE TEMPLATE
    // =====================================================

    public String templateCreated() {
        return getMessage("template.created");
    }

    public String templateUpdated() {
        return getMessage("template.updated");
    }

    public String templateDeleted() {
        return getMessage("template.deleted");
    }

    public String templateNotFound(Object id) {
        return getMessage("template.not.found", id);
    }

    public String templateDuplicateName(String name) {
        return getMessage("template.duplicate.name", name);
    }

    // =====================================================
    // MENSAJES DE PROCESS
    // =====================================================

    public String processCreated() {
        return getMessage("process.created");
    }

    public String processStarted() {
        return getMessage("process.started");
    }

    public String processCompleted() {
        return getMessage("process.completed");
    }

    public String processFailed() {
        return getMessage("process.failed");
    }

    public String processNotFound(Object id) {
        return getMessage("process.not.found", id);
    }

    // =====================================================
    // MENSAJES DE API
    // =====================================================

    public String apiSuccess() {
        return getMessage("api.success");
    }

    public String apiError() {
        return getMessage("api.error");
    }
}
