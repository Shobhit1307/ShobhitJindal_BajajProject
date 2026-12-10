package dev.loanflow.gateway;

import java.util.List;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.stereotype.Component;

/** Startup is complete only when this client can resolve its required downstream services. */
@Component
class DiscoveryReadiness implements HealthIndicator {
  private static final List<String> REQUIRED =
      List.of(
          "auth-service",
          "customer-service",
          "loan-product-service",
          "loan-application-service",
          "loan-servicing-service");
  private final DiscoveryClient discovery;

  DiscoveryReadiness(DiscoveryClient discovery) {
    this.discovery = discovery;
  }

  @Override
  public Health health() {
    var missing = REQUIRED.stream().filter(id -> discovery.getInstances(id).isEmpty()).toList();
    return missing.isEmpty()
        ? Health.up().build()
        : Health.down().withDetail("waitingFor", missing).build();
  }
}
