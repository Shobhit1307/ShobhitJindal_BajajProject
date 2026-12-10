package dev.loanflow.application;

import feign.RequestInterceptor;
import feign.Retryer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;

@Configuration
class FeignConfig {
  @Bean
  RequestInterceptor serviceCredential(@Value("${INTERNAL_TOKEN}") String token) {
    return request -> {
      request.header("X-Service-Token", token);
      var correlation = org.slf4j.MDC.get("correlationId");
      if (correlation != null) request.header("X-Correlation-Id", correlation);
    };
  }

  @Bean
  Retryer noImplicitRetries() {
    return Retryer.NEVER_RETRY;
  }
}
