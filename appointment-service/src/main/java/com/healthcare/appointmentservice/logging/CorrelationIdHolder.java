package com.healthcare.appointmentservice.logging;

import org.slf4j.MDC;

import java.util.UUID;

public class CorrelationIdHolder {
    private static final String CORRELATION_ID_KEY = "correlationId";

    private CorrelationIdHolder() {
    }

    public static String getCorrelationId() {
        String correlationId = MDC.get(CORRELATION_ID_KEY);
        return correlationId != null ? correlationId : generateCorrelationId();
    }

    public static void setCorrelationId(String correlationId) {
        MDC.put(CORRELATION_ID_KEY, correlationId);
    }

    public static void clear() {
        MDC.remove(CORRELATION_ID_KEY);
    }

    public static String generateCorrelationId() {
        return UUID.randomUUID().toString();
    }

    public static String getOrGenerateCorrelationId(String providedId) {
        if (providedId != null && !providedId.isEmpty()) {
            return providedId;
        }
        return generateCorrelationId();
    }
}
