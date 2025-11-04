package com.trading.system.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.time.Duration;
import java.time.Instant;

/**
 * Logs all HTTP requests and responses with timing information.
 * Adds request ID for tracing.
 */
@Component
public class RequestLoggingFilter extends OncePerRequestFilter {
    private static final Logger log = LoggerFactory.getLogger(RequestLoggingFilter.class);
    
    // Skip logging for these paths (health checks, static resources)
    private static final String[] SKIP_PATHS = {
        "/actuator",
        "/swagger-ui",
        "/v3/api-docs",
        "/favicon.ico"
    };

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        
        if (shouldSkipLogging(request.getRequestURI())) {
            filterChain.doFilter(request, response);
            return;
        }

        Instant startTime = Instant.now();
        String requestId = java.util.UUID.randomUUID().toString().substring(0, 8);
        
        // Add request ID to MDC for correlation in logs
        MDC.put("requestId", requestId);
        MDC.put("method", request.getMethod());
        MDC.put("uri", request.getRequestURI());
        MDC.put("userId", "anonymous"); // No authentication

        // Wrap request/response to allow reading body multiple times
        ContentCachingRequestWrapper wrappedRequest = new ContentCachingRequestWrapper(request);
        ContentCachingResponseWrapper wrappedResponse = new ContentCachingResponseWrapper(response);

        try {
            // Log incoming request
            logRequest(wrappedRequest, requestId);
            
            // Process request
            filterChain.doFilter(wrappedRequest, wrappedResponse);
            
        } finally {
            // Log response
            Duration duration = Duration.between(startTime, Instant.now());
            logResponse(wrappedResponse, requestId, duration);
            
            // Copy response body back
            wrappedResponse.copyBodyToResponse();
            
            // Clear MDC
            MDC.clear();
        }
    }

    private void logRequest(HttpServletRequest request, String requestId) {
        StringBuilder logMessage = new StringBuilder();
        logMessage.append("REQUEST [").append(requestId).append("] ");
        logMessage.append(request.getMethod()).append(" ").append(request.getRequestURI());
        
        if (request.getQueryString() != null) {
            logMessage.append("?").append(request.getQueryString());
        }
        
        String clientIp = getClientIpAddress(request);
        if (clientIp != null) {
            logMessage.append(" | IP: ").append(clientIp);
        }
        
        log.info(logMessage.toString());
    }

    private void logResponse(ContentCachingResponseWrapper response, String requestId, Duration duration) {
        int status = response.getStatus();
        String logMessage = String.format(
            "RESPONSE [%s] Status: %d | Duration: %dms",
            requestId, status, duration.toMillis()
        );
        
        if (status >= 400) {
            log.warn(logMessage);
        } else {
            log.info(logMessage);
        }
    }

    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }
        
        return request.getRemoteAddr();
    }

    private boolean shouldSkipLogging(String uri) {
        if (uri == null) {
            return false;
        }
        for (String skipPath : SKIP_PATHS) {
            if (uri.startsWith(skipPath)) {
                return true;
            }
        }
        return false;
    }
}
