# Architecture decision records
All decisions are accepted for the individual training project.

| Decision | Context | Chosen approach | Alternatives considered | Consequences |
|---|---|---|---|---|
| 01 Services and identity | Credentials, profiles, terms, decisions and repayments change independently | Five domain services, separate Auth and Customer; one schema and user per domain | One database and process | More processes, clear ownership and no cross-service joins |
| 02 Transport and discovery | Synchronous lookups and account confirmation need discoverable targets | Eureka, explicit WebFlux gateway routes, LoadBalancer and named OpenFeign clients | Static addresses, message broker | Finite timeouts, no automatic write replay, a temporarily unavailable service can delay an application |
| 03 Security | Backend services must verify identity independently | RSA JWT signed only by Auth, BCrypt, tab-scoped session, separate internal credential | Shared signing key, server sessions | Stateless checks with short expiry; immediate server-side logout revocation is outside scope |
| 04 Consistency | A remote commit can succeed while the response is lost | Local ACID, row locks, unique constraints, persistent approval intent and officer retry | XA, event bus | Temporary pending approvals are visible and recoverable |
| 05 Terms and currency | Historical records must survive edits and rounding | Locked permanent reservation, snapshots, decimal calculations and final residual adjustment | Distributed delete check, binary floating point | A product may remain protected after an abandoned submission |
| 06 Deployment | A reviewer needs a reproducible local stack | Compose, restricted database users, named volumes and generated secrets | Manual-only install, cloud cluster | Fast setup on Docker Desktop; no HA, TLS termination or production recovery |
| 07 Observability | Reviewers need runtime evidence | Actuator, Prometheus and provisioned Grafana | External hosted monitoring | Seven metrics targets, no sensitive IDs in labels; local monitoring endpoints are trusted |
