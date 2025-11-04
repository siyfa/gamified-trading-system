package com.trading.system.config;

import com.trading.system.dto.ApiResponse;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

/**
 * Auto-wraps all success responses in ApiResponse format.
 * Errors are already handled by GlobalExceptionHandler and return unified format.
 */
@RestControllerAdvice(basePackages = "com.trading.system.controller")
public class ResponseWrapperConfig implements ResponseBodyAdvice<Object> {

    @Override
    public boolean supports(MethodParameter returnType, Class<? extends HttpMessageConverter<?>> converterType) {
        // Don't wrap if already an ApiResponse, void, or String (needs special handling)
        Class<?> paramType = returnType.getParameterType();
        return !ApiResponse.class.isAssignableFrom(paramType) &&
               !Void.TYPE.equals(paramType) &&
               !String.class.equals(paramType); // String responses need special serialization handling
    }

    @Override
    public Object beforeBodyWrite(Object body, MethodParameter returnType, MediaType selectedContentType,
                                  Class<? extends HttpMessageConverter<?>> selectedConverterType,
                                  ServerHttpRequest request, ServerHttpResponse response) {
        
        // If it's already an ApiResponse (from error handlers), return as-is
        if (body instanceof ApiResponse) {
            return body;
        }

        // Don't wrap null bodies (typically from ResponseEntity.notFound().build())
        // These will be handled by exception handlers or should pass through
        if (body == null) {
            return body;
        }

        // Wrap success responses (2xx, 3xx)
        return ApiResponse.success(body);
    }
}
