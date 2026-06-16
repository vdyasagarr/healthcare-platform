package com.healthcare.reportservice.config;

import com.healthcare.reportservice.logging.CorrelationIdFeignInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class FeignConfig {

    @Bean
    public CorrelationIdFeignInterceptor correlationIdFeignInterceptor() {
        return new CorrelationIdFeignInterceptor();
    }
}
