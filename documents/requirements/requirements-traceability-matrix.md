# Requirements traceability
Use the IDs in the [SRS](software-requirements-specification.md) with the [case catalogue](../testing/test-cases.md) and [execution report](../testing/test-execution-report.md). Test IDs identify relevant coverage. Changes made after a historical run are called out separately in the report.

| ID | Primary implementation | Evidence or remaining review |
|---|---|---|
| FR-01 | AuthController, IdentityService.register/createOfficer, Access, Officers | API-01, STAFF-01, IdentityTest. Review the registration-to-profile browser transition on this revision. |
| FR-02 | ProfilePage, profileGuard, ProfileService.save, customers.user_id | API-02, UI-01. Recheck the employment selection and redirect during final UI review. |
| FR-03 | ProductController, ProductService.reserve/delete, Finance.emi | API-03, API-06, UNIT-01 |
| FR-04 | ApplicationWorkflow.submit, ProfileClient, TermsClient, ApplicationLedger.submit | API-02, API-03, UI-01 |
| FR-05 | ApplicationLedger.change/confirm, ApplicationWorkflow.approve/retry, ServicingClient | API-04, STAFF-01, TX-02 |
| FR-06 | ServicingService.activate/pay, LoanRepository.ensure, Schedule.build | API-05, TX-01, TX-02, DB-01 |
| FR-07 | ApplicationLedger.counts, ProfileService.summaries, MonitoringController, AdminProfile | MON-01, MON-02, UI-03 cover underlying tools. The admin snapshot has separate unit and browser checks. |
| NFR-01 | GatewaySecurity, service security chains, InternalAccess, database/init and .gitignore | API-01, API-02, API-05, DB-02, submission file audit |
| NFR-02 | FeignConfig, client timeout properties, ledger and servicing transaction boundaries | API-04, API-05, TX-01, TX-02 |
| NFR-03 | Compose, Maven wrapper, npm lockfile, SQL scripts, deployment guides | DB-01, CLEAN-01 (historical local clone), current build and configuration checks |
