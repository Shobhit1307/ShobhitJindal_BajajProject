package dev.loanflow.gateway;

import com.fasterxml.jackson.databind.JsonNode;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.HashMap;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@RestController
class MonitoringController {
  static final List<String> SERVICES = List.of("service-registry", "api-gateway", "auth-service",
      "customer-service", "loan-product-service", "loan-application-service", "loan-servicing-service");
  record Target(String service, String status, Instant lastScrape) {}
  record Scrapes(boolean reachable, List<Target> targets) {}
  record Snapshot(Instant checkedAt, Scrapes prometheus, String grafana) {}

  private final WebClient prometheus;
  private final WebClient grafana;

  MonitoringController(WebClient.Builder builder,
      @Value("${MONITORING_PROMETHEUS_URL:http://127.0.0.1:9090}") String prometheusUrl,
      @Value("${MONITORING_GRAFANA_URL:http://127.0.0.1:3000}") String grafanaUrl) {
    prometheus = builder.clone().baseUrl(prometheusUrl).build();
    grafana = builder.clone().baseUrl(grafanaUrl).build();
  }

  // Read only fixed infrastructure endpoints. Never forward the user's JWT or raw target metadata.
  @GetMapping("/api/v1/admin/monitoring")
  Mono<ResponseEntity<Snapshot>> status() {
    var targets = read(prometheus, "/api/v1/targets?state=active")
        .map(data -> summarize(data, Instant.now()))
        .onErrorReturn(new Scrapes(false, List.of()));
    var dashboard = read(grafana, "/api/health")
        .map(data -> "ok".equals(data.path("database").asText()) ? "UP" : "DEGRADED")
        .onErrorReturn("UNAVAILABLE");
    return Mono.zip(targets, dashboard, (p, g) -> ResponseEntity.ok().cacheControl(CacheControl.noStore())
        .body(new Snapshot(Instant.now(), p, g)));
  }

  private Mono<JsonNode> read(WebClient client, String path) {
    return client.get().uri(path).retrieve().bodyToMono(JsonNode.class)
        .switchIfEmpty(Mono.error(new IllegalStateException("Empty monitoring response")))
        .timeout(Duration.ofSeconds(3));
  }

  static Scrapes summarize(JsonNode response, Instant now) {
    var rows = response.path("data").path("activeTargets");
    if (!"success".equals(response.path("status").asText()) || !rows.isArray()) {
      return new Scrapes(false, List.of());
    }
    var found = new HashMap<String, Target>();
    for (var row : rows) {
      var labels = row.path("labels");
      String name = labels.path("service").asText();
      if (!"loanflow".equals(labels.path("job").asText()) || !SERVICES.contains(name)) continue;
      Instant last;
      try { last = Instant.parse(row.path("lastScrape").asText()); }
      catch (java.time.format.DateTimeParseException invalid) { last = null; }
      String health = row.path("health").asText();
      String status = last == null || last.isBefore(now.minusSeconds(45)) ? "STALE"
          : "up".equals(health) ? "UP" : "down".equals(health) ? "DOWN" : "UNKNOWN";
      found.put(name, new Target(name, status, last));
    }
    return new Scrapes(true, SERVICES.stream().map(name ->
        found.getOrDefault(name, new Target(name, "MISSING", null))).toList());
  }
}
