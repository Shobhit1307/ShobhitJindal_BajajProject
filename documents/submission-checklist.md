# Submission checklist
| Guideline | Evidence | Status |
|---|---|---|
| Business scope, roles and acceptance criteria | [Project overview](requirements/project-overview.md), [SRS](requirements/software-requirements-specification.md), [traceability](requirements/requirements-traceability-matrix.md) | Documented |
| Meaningful services, REST contracts and design | [High-level design](architecture/high-level-design.md), [low-level design](architecture/low-level-design.md), [decisions](adr/decisions.md), [API reference](api/api-documentation.md) | Implemented and documented |
| Relational schema, sample data, integrity and ownership | [Schema](../database/schema.sql), [sample data](../database/sample-data.sql), [database design](database/database-design.md), [ER diagram](database/er-diagram.md) | Implemented. MySQL integration evidence is in the execution report. |
| Runnable backend and frontend, reproducible configuration | [README](../README.md), [execution guide](deployment/execution-guide.md), [.env.example](../.env.example) | Maven packaging, Angular production build and Compose validation passed. |
| UI journey, positive and negative tests, screenshots | [Demo guide](demo-guide.md), [test cases](testing/test-cases.md), [execution report](testing/test-execution-report.md), [existing screenshots](screenshots/README.md) | Historical runtime evidence plus current source verification. Screenshots preserved. |
| Secret exclusions, attribution and known issues | [Git exclusions](../.gitignore), [README disclosure](../README.md), [limitations](known-limitations.md) | Local tracked-file checks and AI assistance disclosure included. |
| Final participant review | Register → complete profile → submit; open Admin profile and inspect monitoring | Pending on the final deployed configuration. |
| Public repository and clean remote clone | Participant pushes manually, clones into a new directory and follows the execution guide | Pending. Historical local-clone evidence is for revision 038a998. |
