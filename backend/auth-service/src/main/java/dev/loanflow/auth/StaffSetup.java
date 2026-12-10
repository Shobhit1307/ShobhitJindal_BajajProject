package dev.loanflow.auth;

import org.springframework.boot.ApplicationRunner;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;

@Configuration
class StaffSetup {
    @Bean ApplicationRunner provision(IdentityService service, @Value("${ADMIN_PASSWORD}") String admin,
            @Value("${OFFICER_PASSWORD}") String officer) {
        return args -> {
            service.provision("admin@example.test", admin, "ADMIN");
            service.provision("officer@example.test", officer, "LOAN_OFFICER");
        };
    }
}
