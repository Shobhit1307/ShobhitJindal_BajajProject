# Component and deployment diagram
```mermaid
flowchart TD
  UI["Angular 21 / Nginx :4200"] --> GW["WebFlux Gateway :8080"]
  GW --> AU["Auth :8081"]
  GW --> CU["Customer :8082"]
  GW --> PR["Product :8083"]
  GW --> AP["Application :8084"]
  GW --> SE["Servicing :8085"]
  AP -->|Feign profile| CU
  AP -->|Feign reserve| PR
  AP -->|Feign activate| SE
  GW -. discovery .-> EU["Eureka :8761"]
  AP -. discovery .-> EU
  AU --> DB1[(auth)]
  CU --> DB2[(customer)]
  PR --> DB3[(product)]
  AP --> DB4[(application)]
  SE --> DB5[(servicing)]
  PM["Prometheus :9090"] -->|scrapes all seven Java processes| GW
  GF["Grafana :3000"] --> PM
```
Six Eureka clients register and fetch the registry. The five service databases share one MySQL 8.4 container and one data volume. Only the gateway, portal, registry and monitoring tools publish loopback ports.

![Service map with ports and service-owned data](architecture.svg)
