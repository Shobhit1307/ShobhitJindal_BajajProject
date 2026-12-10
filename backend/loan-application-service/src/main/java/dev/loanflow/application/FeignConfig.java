package dev.loanflow.application;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import feign.RequestInterceptor;
import feign.Retryer;

@Configuration
class FeignConfig {
    @Bean RequestInterceptor serviceCredential(@Value("${INTERNAL_TOKEN}") String token) {
        return request -> request.header("X-Service-Token",token);
    }
    @Bean Retryer noImplicitRetries() { return Retryer.NEVER_RETRY; }
}
