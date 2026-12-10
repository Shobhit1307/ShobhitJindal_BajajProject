# Requirements traceability
| Handbook area | Implementation target | Acceptance evidence |
|---|---|---|
| Functional scope | Product CRUD, filters and customer → officer → repayment journey | Gateway and browser workflow |
| Service boundaries | Seven processes, five schemas, blocking domain services | Route configuration and database grants |
| Design and data | Layered services, DTOs, local FKs, decimal snapshots | Architecture, ER diagram and schema |
| Validation and security | Signed tokens, roles, ownership, local transactions | Negative API tests |
| Frontend | Angular Router, reactive forms, HttpClient | Production build and UI cases |
| Reproduction | Compose, local keys, metrics and fresh-volume seed | Clean checkout, restart and scrape checks |
| Submission | README, contracts, screenshots, honest results, local commits | Testing report and Git inventory |
