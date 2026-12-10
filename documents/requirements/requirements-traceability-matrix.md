# Requirements traceability
| Submission area | Implementation and documentation | Acceptance evidence |
|---|---|---|
| Functional scope | Product CRUD and search, three roles, application and loan lifecycle | API-01 through API-05 and UI-01 |
| Service boundaries | Seven processes, five schemas, blocking domain services and reactive gateway | Route contracts, five grants, seven Prometheus targets |
| Design and data | Controller → service → repository, DTOs, local FKs, decimal snapshots | Architecture and ER diagrams, schema and DB-02 |
| Validation and security | Signed tokens, roles, ownership, local transactions | UNIT-01, API-01, API-02, TX-01 and TX-02 |
| Frontend | Angular Router, reactive forms, HttpClient, guarded portals | WEB-01, UI-01, UI-02 and screenshots |
| Reproduction and monitoring | Compose, local keys, Prometheus, Grafana and fresh-volume seed | Restart and clean checkout, DB-01, MON-01 and MON-02 |
| Submission | README, API contracts, demo guide, screenshots, disclosure and local commits | Execution report and tracked-file audit. Remote push requires participant approval. |
