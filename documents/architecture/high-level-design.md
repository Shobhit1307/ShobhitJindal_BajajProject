# System design
Angular calls five public route groups through Nginx or the Angular development proxy. The gateway validates bearer tokens and selects an instance using Eureka and Spring Cloud LoadBalancer. Each domain service validates authorization and uses only its own MySQL schema. Eureka supplies addresses and never forwards domain requests.
The application service calls customer for profile lookup, product for locked terms reservation, and servicing for idempotent account activation. The pending decision commits before the activation call. Officers retry uncertain outcomes with the same application ID. Servicing serializes payments per account and stores unique installment and request references.

## Startup and discovery
The gateway health indicator requires five domain targets in its discovery view. Application health requires customer, product and servicing instances. Clients refresh the registry every five seconds. The local registry serves the current read/write cache, and the second LoadBalancer cache is disabled. These checks reduce the interval in which a process can accept traffic before discovering a required dependency. A subsequent outage can still surface as a controlled remote failure.

## Runtime boundaries

| Owner | Process and port | Persistent data or responsibility |
|---|---|---|
| Web client | Angular served by Nginx, host 4200 | Session token in tab storage. Same-origin /api requests are proxied to the gateway. |
| Infrastructure | WebFlux Gateway 8080 and Eureka 8761 | Explicit discovery routes and JWT access rules. The gateway also serves the admin monitoring summary. |
| Identity | Auth 8081 | Users, normalized email, BCrypt hashes and role. Registration issues a customer session. Only admins provision additional officers. |
| Customer | Customer 8082 | Profile, employment, contact details and income in loanflow_customer_db |
| Catalogue | Product 8083 | Loan products, limits, rates, active status and deletion protection in loanflow_product_db |
| Origination | Application 8084 | Applications, frozen terms and decision history in loanflow_application_db |
| Servicing | Servicing 8085 | Accounts, installments and payment receipts in loanflow_servicing_db |

The auth database is loanflow_auth_db. These five databases share a MySQL 8.4 container. Each service has its own login and database privileges. The standalone registry has no domain database. Docker Compose names resolve inside the network. Published ports bind to loopback, while MySQL and domain services stay private by default.

## Trust and observability
Auth owns the RSA private key. The gateway and business services verify JWTs with the public key. Service methods and scoped lookups enforce role and ownership even after routing. Internal profile, reservation and activation endpoints require a service credential and have no public gateway route. OpenFeign uses a two-second connect timeout and a 4.5-second read timeout.

Prometheus scrapes seven Spring processes every ten seconds. Grafana queries Prometheus for availability, JVM, HTTP and pool panels. The admin profile requests a read-only snapshot from the gateway, which checks both monitoring tools independently. The published Prometheus port is a separate local operator interface. See the [component diagram](architecture-diagram.md), [sequence diagrams](sequence-diagrams.md) and [monitoring guide](../deployment/monitoring-guide.md).
