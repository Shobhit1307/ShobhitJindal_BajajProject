# Reviewer test cases
The local Compose stack must be running with seeded products and generated staff credentials unless a row specifies otherwise. Tests create fictional identities and never move funds. The identifiers below refer to the [execution report](test-execution-report.md).

| ID | Scenario and precondition | Steps and input | Expected | Observed status and evidence |
|---|---|---|---|---|
| UNIT-01 | Business rules with Java 21 | Run ./mvnw test | Eleven tests pass across identity, catalogue, eligibility, lifecycle, EMI and payment validation | Passed, Maven Surefire summary |
| WEB-01 | Client forms, guard and HTTP service | Run npm test -- --watch=false | Invalid fields blocked, protected route redirects, token attached only to API | Passed, four Vitest assertions groups |
| API-01 | Role and uniqueness | Register with role property, register valid customer twice, login all roles | Invalid role property 400, CUSTOMER 201, duplicate 409, logins issue tokens | Passed, verify.py |
| API-02 | Profile and authorization | Submit before profile, try negative income, save same profile twice, request staff list as customer | 422, 400, same profile ID, 403 | Passed, verify.py |
| API-03 | Product and case safeguards | Create and deactivate a test product, filter and delete; submit with another product and delete it; attempt approve before review | Unused deletion 204, referenced deletion and illegal transition 409 | Passed, verify.py |
| API-04 | Unavailable servicing during approval | Run verify.py --recovery, approve during outage, restore service, retry | 202 pending, then one account and one final confirmation | Passed, recovery log |
| API-05 | Payment and ownership | Create ₹30,000 loan at 12% for 3 months; submit partial and concurrent duplicate payments; view from another login; finish schedule | Invalid payment rejected, one receipt on replay, foreign record hidden, final balance zero | Passed, verify.py and repayment screenshot |
| TX-01 | Schedule transaction rollback | Fail installment two for one test application in verify-transactions.py | No partially created account or schedule; application pending | Passed, MySQL rollback check |
| TX-02 | Account activation replay | Restore database, retry, then send two simultaneous copies of internal activation | Same account returned twice and exactly three schedule rows | Passed, MySQL replay check |
| DB-01 | Persistence | Restart stack after verify.py; run --persistence | Original login, receipt, zero balance and three payments preserved | Passed, restart probe |
| DB-02 | Ownership and reconciliation | Run check-database.sh | Five isolated DML grants, eight InnoDB tables, zero inconsistent balances | Passed, SQL inspection |
| UI-01 | Browser journey | Register, profile, quote, submit, approve as officer, pay as customer, inspect catalogue as admin | Case approved, receipt visible, balance reduced | Passed, Chrome journey and screenshots |
| UI-02 | Mobile layout | Open catalogue at 390 × 844 | Education product visible, page width fits | Passed, mobile catalogue screenshot |
| MON-01 | Scrape health | Query Prometheus targets | Seven UP targets | Passed, monitoring-check.py |
| MON-02 | Dashboard data | Load provisioned dashboard and evaluate queries via Grafana | Availability, latency, requests, errors, CPU, heap and connection pool queries succeed | Passed, monitoring-check.py |
| UI-03 | Grafana UI | Authenticate to Grafana, open provisioned dashboard | Chart canvas and service legend visible | Passed, grafana.png |
| API-06 | Postman collection | Set local staff variables, run all 32 requests in order | All status assertions pass | Passed, Newman 6.2.1, 32/32 |
| CLEAN-01 | Clean checkout | Clone locally, create separate secrets, start fresh stack on separate ports, run gateway workflow | All services ready, fresh schema, payment and portal proxy work | Passed on application revision 038a998 |
| STAFF-01 | Admin hires an officer | Create an unused staff login, sign in, approve one case and reject another | Admin-only creation, no overwritten identity, both decisions attributed to the new officer | Passed, officer-onboarding.spec.ts and admin-add-officer.png |
