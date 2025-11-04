package com.trading.system.config;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;

/**
 * Web configuration for registering filters.
 * RequestLoggingFilter is registered with highest precedence to log all requests.
 */
@Configuration
public class WebConfig {
    
    @Bean
    public FilterRegistrationBean<RequestLoggingFilter> requestLoggingFilterRegistration(RequestLoggingFilter filter) {
        FilterRegistrationBean<RequestLoggingFilter> registrationBean = new FilterRegistrationBean<>();
        registrationBean.setFilter(filter);
        registrationBean.setOrder(Ordered.HIGHEST_PRECEDENCE); // Log before security filters
        registrationBean.addUrlPatterns("/api/*");
        registrationBean.setName("requestLoggingFilter");
        return registrationBean;
    }
}

