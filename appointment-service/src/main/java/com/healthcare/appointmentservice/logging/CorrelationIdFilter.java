package com.healthcare.appointmentservice.logging;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Slf4j
public class CorrelationIdFilter extends OncePerRequestFilter {

    public static final String CORRELATION_ID_HEADER = "X-Correlation-ID";
    public static final String TRACE_ID_HEADER = "X-Trace-ID";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        try {
            // Try to get correlation ID from incoming request headers
            String correlationId = request.getHeader(CORRELATION_ID_HEADER);
            if (correlationId == null || correlationId.isEmpty()) {
                correlationId = request.getHeader(TRACE_ID_HEADER);
            }

            // Generate new correlation ID if not provided
            correlationId = CorrelationIdHolder.getOrGenerateCorrelationId(correlationId);

            // Set correlation ID in MDC for logging context
            CorrelationIdHolder.setCorrelationId(correlationId);

            // Add correlation ID to response headers for client tracking
            response.setHeader(CORRELATION_ID_HEADER, correlationId);
            response.setHeader(TRACE_ID_HEADER, correlationId);

            log.debug("Processing request with correlationId: {}", correlationId);

            filterChain.doFilter(request, response);
        } finally {
            // Clear MDC context after request processing
            CorrelationIdHolder.clear();
        }
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
        String path = request.getRequestURI();
        // Don't filter actuator endpoints
        return path.startsWith("/actuator");
    }
}
