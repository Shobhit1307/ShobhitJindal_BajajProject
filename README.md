# LoanFlow
**Loan Origination & Repayment Management System** · Shobhit Jindal · Individual software engineering training submission for Bajaj Finance Limited.

LoanFlow follows a fictional loan from application to its final simulated payment. Customers can see their terms, decision history and balance. Officers have an auditable review queue. Administrators maintain the product catalogue. This educational project has no affiliation with a live financial product and processes no real money.

![LoanFlow service architecture](documents/architecture/architecture.svg)

## Run the project
From the repository root, with Docker Desktop, Docker Compose, OpenSSL and Python 3 installed:
```bash
./scripts/setup.sh
docker compose up --build -d --wait
python3 scripts/seed-demo.py
```
Start with the [submission checklist](documents/submission-checklist.md) for evidence and outstanding reviewer actions. Open **[the portal](http://127.0.0.1:4200)**. Read the three local sign-ins in `.local/demo-accounts.txt`. For a five-minute customer, officer and admin demonstration, follow the [UI walkthrough and example data](documents/demo-guide.md). On first startup, allow Eureka time to populate its client caches. To stop, run `docker compose down`. This preserves application data.

| Role | Demo sign-in | What to try |
|---|---|---|
| Customer | mira.demo@example.test | Profile, EMI estimate, applications, active loan schedule and simulated payments |
| Loan officer | officer@example.test | Filter the queue, review snapshots, approve or reject with remarks, retry a pending activation |
| Administrator | admin@example.test | Create loan officers, manage products, view customer summaries and application statistics |

## Architecture and ports
| Component | Port | Responsibility |
|---|---:|---|
| Angular / Nginx | 4200 | Same-origin browser portal and API proxy |
| API Gateway | 8080 | WebFlux, JWT validation and five explicit discovery routes |
| Service Registry | 8761 | Netflix Eureka registrations and lookup |
| Auth | 8081 | Credentials, BCrypt, role provisioning, RSA token issuance |
| Customer | 8082 | Profile, contact details and income |
| Loan Product | 8083 | Illustrative catalogue, quotes and locked reservations |
| Loan Application | 8084 | Eligibility, snapshots, officer decisions and recoverable activation |
| Loan Servicing | 8085 | Accounts, amortization, next-installment payments and closure |
| MySQL | 3306 | Five isolated InnoDB databases, eight tables and restricted users |
| Prometheus / Grafana | 9090 / 3000 | Seven scrape targets and a provisioned dashboard |

The application service calls Customer, Product and Servicing synchronously through three named OpenFeign clients using Eureka and Spring Cloud LoadBalancer. The gateway uses the supported `spring.cloud.gateway.server.webflux.routes` namespace. Business-service and MySQL ports are private in the default deployment. See [all public routes, Feign calls, timeouts and failures](documents/api/api-documentation.md).

## Verified versions
| Layer | Baseline |
|---|---|
| Java and Maven | JDK 21.0.9 host, Temurin 21.0.13.1 container runtime, Maven Wrapper 3.3.4 / Maven 3.9.16, image builder Maven 3.9.11 |
| Spring | Boot 3.5.16, Cloud BOM 2025.0.3, Gateway 4.3.5, Netflix 4.3.3, OpenFeign 4.3.3, Commons / LoadBalancer 4.3.3 |
| Browser app | Angular 21.2.27, local CLI 21.2.32, TypeScript 5.9.3, RxJS 7.8.2, Node 24.12.0, npm 11.6.2 |
| Persistence and delivery | MySQL 8.4.13, Connector/J 9.7.0, Hibernate 6.6.53.Final, Nginx 1.28.3, Docker 29.5.3, Compose 5.1.4 on Apple Silicon |
| Observability and QA | Micrometer 1.15.12, Prometheus 3.5.0, Grafana 12.1.1, Vitest 4.1.12, Playwright 1.57.0, JUnit Jupiter 5.12.2, Mockito 5.17.0 |

The [Spring compatibility table](https://spring.io/projects/spring-cloud/) pairs Boot 3.5.x with Cloud 2025.0.x. The [release announcement](https://spring.io/blog/2026/06/11/spring-cloud-2025-0-3-aka-northfields-has-been-released/) records the end of open-source support. This local training baseline retains JUnit 5. [Gateway 4.3 properties](https://docs.spring.io/spring-cloud-gateway/reference/4.3/configprops.html) list the WebFlux routes namespace. [Angular's compatibility table](https://angular.dev/reference/versions) confirms Node 24 and local TypeScript 5.9.

## Data, execution and tests
The authoritative [schema](database/schema.sql) and [fictional seed catalogue](database/sample-data.sql) initialize on a new volume. Each service validates its own schema at boot. Existing volumes retain their data. Setup generates private, local credentials and signing keys. Never commit .env, .local or signing keys.
```bash
./mvnw test
(cd frontend/angular-app && npm ci && npm test -- --watch=false && npm run build)
python3 scripts/verify.py
./scripts/check-database.sh
python3 scripts/monitoring-check.py
```
For local development, start MySQL with the [development override](compose.dev.yml), build with `./mvnw package`, run each Java process with `scripts/run-service.sh`, then start Angular with `npm start`. The [execution guide](documents/deployment/execution-guide.md) has the exact commands, ports, startup order, recovery tests and shutdown steps. [Prometheus targets](http://127.0.0.1:9090/targets), [Grafana dashboard](http://127.0.0.1:3000/d/loanflow/loanflow-operations) and [Eureka](http://127.0.0.1:8761) are local. See the [monitoring guide](documents/deployment/monitoring-guide.md) and [troubleshooting guide](documents/deployment/troubleshooting-guide.md).

## Submission contents
| Location | Contents |
|---|---|
| backend/ | Seven independently runnable Spring Boot modules and a shared image build |
| frontend/angular-app/ | Standalone Angular pages, API service, role guard, unit and browser tests |
| database/, monitoring/, scripts/ | SQL and users, telemetry provisioning, setup, demo data and verification |
| postman/ | [Collection with positive and negative requests](postman/LoanFlow.postman_collection.json) |
| documents/requirements/ | [Project overview](documents/requirements/project-overview.md), [SRS](documents/requirements/software-requirements-specification.md) and [traceability](documents/requirements/requirements-traceability-matrix.md) |
| documents/architecture/, documents/adr/ | [Design](documents/architecture/high-level-design.md), [class and transaction boundaries](documents/architecture/low-level-design.md), [service diagram](documents/architecture/architecture-diagram.md), [sequences](documents/architecture/sequence-diagrams.md) and [decisions](documents/adr/decisions.md) |
| documents/database/, documents/api/ | [Data design](documents/database/database-design.md), [ER diagram](documents/database/er-diagram.md), [dictionary](documents/database/data-dictionary.md) and API contracts |
| documents/testing/, documents/screenshots/ | [Strategy](documents/testing/test-strategy.md), [cases](documents/testing/test-cases.md), [execution evidence](documents/testing/test-execution-report.md) and [screenshots](documents/screenshots/README.md) |

![An actual LoanFlow repayment schedule and simulated receipt](documents/screenshots/repayment.png)

## Limitations, authorship and acknowledgements
The participant is Shobhit Jindal. This is an individual training submission. Codex assisted with design, implementation, tests, documentation and screenshot capture. Angular CLI generated the initial workspace and Apache Maven supplied the wrapper. The participant should review the code, explain the design decisions and verify the submission personally. Acknowledgements to the Spring, Angular, MySQL, Docker, Prometheus and Grafana communities.
New customers are signed in on registration and directed to profile completion. Administrators can open **Admin profile** for a live monitoring summary. The standalone Prometheus UI is bound to localhost and has no LoanFlow login. See [known limitations](documents/known-limitations.md). A sensible future improvement is upgrading the Spring baseline and expanding the test matrix across platforms. Production lending, real payment processing and credit scoring are outside scope.
