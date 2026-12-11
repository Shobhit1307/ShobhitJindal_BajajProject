package dev.loanflow.gateway;

import static org.junit.jupiter.api.Assertions.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class MonitoringControllerTest {
  private final ObjectMapper json = new ObjectMapper();

  @Test void distinguishesFailedStaleAndMissingTargets() throws Exception {
    var data = json.readTree("""
        {"status":"success","data":{"activeTargets":[
          {"labels":{"job":"loanflow","service":"auth-service"},"health":"up","lastScrape":"2026-12-11T09:59:59Z"},
          {"labels":{"job":"loanflow","service":"api-gateway"},"health":"down","lastScrape":"2026-12-11T09:59:54Z"},
          {"labels":{"job":"loanflow","service":"service-registry"},"health":"up","lastScrape":"2026-12-11T09:57:00Z"},
          {"labels":{"job":"another-job","service":"customer-service"},"health":"up","lastScrape":"2026-12-11T09:59:57Z"}
        ]}}
        """);
    var result = MonitoringController.summarize(data, Instant.parse("2026-12-11T10:00:00Z"));
    assertTrue(result.reachable());
    assertEquals(java.util.List.of("STALE","DOWN","UP","MISSING","MISSING","MISSING","MISSING"),
        result.targets().stream().map(MonitoringController.Target::status).toList());
  }

  @Test void unusableResponseDoesNotReportHealthy() throws Exception {
    var result = MonitoringController.summarize(json.readTree("{\"status\":\"error\"}"),Instant.now());
    assertFalse(result.reachable());
    assertTrue(result.targets().isEmpty());
  }
}
