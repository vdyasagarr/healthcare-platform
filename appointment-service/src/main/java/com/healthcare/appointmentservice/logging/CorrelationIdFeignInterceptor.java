package com.healthcare.appointmentservice.logging;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;

@Slf4j
public class CorrelationIdFeignInterceptor implements RequestInterceptor {

    public static final String CORRELATION_ID_HEADER = "X-Correlation-ID";

    @Override
    public void apply(RequestTemplate template) {
        String correlationId = MDC.get("correlationId");

        if (correlationId != null) {
            template.header(CORRELATION_ID_HEADER, correlationId);
            log.debug("Added correlation ID {} to Feign request", correlationId);
        } else {
            String newCorrelationId = CorrelationIdHolder.generateCorrelationId();
            template.header(CORRELATION_ID_HEADER, newCorrelationId);
            log.debug("Generated new correlation ID {} for Feign request", newCorrelationId);
        }
    }
}
