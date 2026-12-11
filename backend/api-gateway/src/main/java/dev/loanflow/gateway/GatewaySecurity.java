package dev.loanflow.gateway;

import static org.springframework.security.config.Customizer.withDefaults;

import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;

@Configuration
class GatewaySecurity {
  @Bean
  SecurityWebFilterChain routes(ServerHttpSecurity http) {
    return http.csrf(c -> c.disable())
        .authorizeExchange(
            a ->
                a.pathMatchers("/actuator/health", "/actuator/prometheus")
                    .permitAll()
                    .pathMatchers(HttpMethod.POST, "/api/v1/auth/register", "/api/v1/auth/login")
                    .permitAll()
                    .pathMatchers(HttpMethod.GET, "/api/v1/admin/monitoring")
                    .hasAuthority("SCOPE_ADMIN")
                    .pathMatchers(HttpMethod.POST, "/api/v1/auth/officers")
                    .hasAuthority("SCOPE_ADMIN")
                    .pathMatchers(
                        HttpMethod.GET,
                        "/api/v1/loan-products",
                        "/api/v1/loan-products/*",
                        "/api/v1/loan-products/*/quote")
                    .permitAll()
                    .pathMatchers("/api/v1/loan-products/**", "/api/v1/customers/summary")
                    .hasAuthority("SCOPE_ADMIN")
                    .pathMatchers("/api/v1/customers/me", "/api/v1/loans/**")
                    .hasAuthority("SCOPE_CUSTOMER")
                    .pathMatchers(HttpMethod.POST, "/api/v1/applications")
                    .hasAuthority("SCOPE_CUSTOMER")
                    .pathMatchers(HttpMethod.POST, "/api/v1/applications/**")
                    .hasAuthority("SCOPE_LOAN_OFFICER")
                    .pathMatchers("/api/v1/applications/**")
                    .authenticated()
                    .anyExchange()
                    .denyAll())
        .oauth2ResourceServer(o -> o.jwt(withDefaults()))
        .build();
  }
}
