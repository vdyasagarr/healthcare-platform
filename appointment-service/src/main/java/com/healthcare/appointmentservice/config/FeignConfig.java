package com.healthcare.appointmentservice.config;

import com.healthcare.appointmentservice.logging.CorrelationIdFeignInterceptor;
import feign.codec.ErrorDecoder;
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
