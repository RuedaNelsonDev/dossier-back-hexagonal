package com.dunewave.dossier.infrastructure.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

/**
 * Filter that manages MDC (Mapped Diagnostic Context) for request correlation.
 * Generates a unique correlationId for each request and extracts user context.
 */
@Slf4j
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class LoggingFilter extends OncePerRequestFilter {

    public static final String CORRELATION_ID_HEADER = "X-Correlation-Id";
    public static final String CORRELATION_ID_KEY = "correlationId";
    public static final String USER_ID_KEY = "userId";
    public static final String CUSTOMER_ID_KEY = "customerId";
    public static final String REQUEST_METHOD_KEY = "requestMethod";
    public static final String REQUEST_URI_KEY = "requestUri";

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        long startTime = System.currentTimeMillis();

        try {
            // Generate or extract correlation ID
            String correlationId = extractOrGenerateCorrelationId(request);

            // Set MDC values
            MDC.put(CORRELATION_ID_KEY, correlationId);
            MDC.put(REQUEST_METHOD_KEY, request.getMethod());
            MDC.put(REQUEST_URI_KEY, request.getRequestURI());

            // Extract user ID from request if available (e.g., from JWT or session)
            extractUserContext(request);

            // Add correlation ID to response header
            response.setHeader(CORRELATION_ID_HEADER, correlationId);

            log.debug("Request started [method={}, uri={}, correlationId={}]",
                    request.getMethod(), request.getRequestURI(), correlationId);

            // Continue with the filter chain
            filterChain.doFilter(request, response);

            long duration = System.currentTimeMillis() - startTime;
            log.debug("Request completed [method={}, uri={}, status={}, duration={}ms]",
                    request.getMethod(), request.getRequestURI(), response.getStatus(), duration);

        } finally {
            // Always clear MDC to prevent memory leaks
            MDC.clear();
        }
    }

    /**
     * Extracts correlation ID from request header or generates a new one.
     */
    private String extractOrGenerateCorrelationId(HttpServletRequest request) {
        String correlationId = request.getHeader(CORRELATION_ID_HEADER);
        if (correlationId == null || correlationId.isBlank()) {
            correlationId = UUID.randomUUID().toString();
        }
        return correlationId;
    }

    /**
     * Extracts user context from the request.
     * This can be extended to extract from JWT tokens, sessions, or other auth mechanisms.
     */
    private void extractUserContext(HttpServletRequest request) {
        // Extract user ID from header (can be set by auth filter or gateway)
        String userId = request.getHeader("X-User-Id");
        if (userId != null && !userId.isBlank()) {
            MDC.put(USER_ID_KEY, userId);
        }

        // Extract customer ID from header or path
        String customerId = request.getHeader("X-Customer-Id");
        if (customerId != null && !customerId.isBlank()) {
            MDC.put(CUSTOMER_ID_KEY, customerId);
        }

        // Try to extract customer ID from path (e.g., /customers/{customerId}/...)
        String path = request.getRequestURI();
        if (path.contains("/customers/")) {
            try {
                String[] parts = path.split("/customers/");
                if (parts.length > 1) {
                    String idPart = parts[1].split("/")[0];
                    if (idPart.matches("\\d+")) {
                        MDC.put(CUSTOMER_ID_KEY, idPart);
                    }
                }
            } catch (Exception e) {
                // Ignore parsing errors
            }
        }
    }

    /**
     * Utility method to set customer ID in MDC from application code.
     */
    public static void setCustomerId(Long customerId) {
        if (customerId != null) {
            MDC.put(CUSTOMER_ID_KEY, customerId.toString());
        }
    }

    /**
     * Utility method to set user ID in MDC from application code.
     */
    public static void setUserId(Long userId) {
        if (userId != null) {
            MDC.put(USER_ID_KEY, userId.toString());
        }
    }

    /**
     * Gets the current correlation ID from MDC.
     */
    public static String getCorrelationId() {
        return MDC.get(CORRELATION_ID_KEY);
    }
}
