# Test execution report
## Final polish verification — 11 December 2026
On the current source, `./mvnw -B -ntp package` packaged all seven Java services and passed **13 JUnit tests** with zero failures, errors or skips. The gateway suite includes two monitoring-summary tests. `npm run build` completed the Angular production build (350.87 kB initial bundle). The latest available Angular unit run on this source passed **5 of 5** tests. Compose configuration validated with the Prometheus host mapping restored. The final pass did not restart containers, regenerate screenshots or repeat browser, Newman or fresh-clone suites.

## Historical workflow evidence
Executed on macOS ARM64 with Java 21, Angular 21 and Docker Desktop. All customer information, payments and receipts in the evidence are fictional.

| Verification | Observed result | Reproduce |
|---|---|---|
| Java build and unit tests | Seven runnable modules packaged. Eleven JUnit tests passed with zero failures, errors or skips. | ./mvnw -B -ntp package |
| Angular | Production compilation succeeded. Four Vitest tests passed. | npm run build and npm test -- --watch=false in frontend/angular-app |
| Gateway and API | Five public route groups resolved through Eureka. The 32-request Postman collection passed all 32 status assertions using Newman 6.2.1. | Import the collection and set both local staff password variables. |
| Domain integration | Registration, profile validation, catalogue CRUD, reserved deletion protection, transitions, ownership, full repayment and concurrent payment replay passed against MySQL. | python3 scripts/verify.py |
| Activation recovery | Stopping servicing caused HTTP 202. After restart an officer retry confirmed exactly one account. History contained one pending and one approved event. | python3 scripts/verify.py --recovery |
| Local atomicity | A scoped database failure during the second installment rolled back account creation. Subsequent activation and two parallel replays returned one account and three installments. | python3 scripts/verify-transactions.py |
| Persistence and isolation | The original login, three payments, payment reference and zero outstanding balance survived a complete stack restart. Eight InnoDB tables, five restricted database grants, zero inconsistent balances. | Restart and run scripts/verify.py --persistence, then scripts/check-database.sh |
| Browser | A Chrome customer registered, completed a profile, obtained a quote, submitted a case, approved it as an officer, then paid as the customer. Admin catalogue and mobile layout were checked. | frontend/angular-app/e2e/journey.spec.ts and the screenshots directory |
| Monitoring | All seven Prometheus targets UP. Seven Grafana queries returned successfully. Verified real dashboard canvas and service legend in Chrome. | python3 scripts/monitoring-check.py and Grafana screenshot |
| Demo accounts | Seed executed twice. Existing demo records were preserved. Password file has owner-only permissions and is ignored by Git. | python3 scripts/seed-demo.py |

The first restart uncovered an Nginx cached address and a 502 from the portal. Nginx now refreshes Docker DNS. A cold-start check also exposed a 503 before Feign discovery warmed up; the gateway and application health indicators now check their required targets. Fast automated form entry exposed a registration initialization race. The final handoff records the targeted regression results below.

The submission has not been pushed to GitHub. The participant will publish manually and verify a remote clone afterward. The original handbook, credentials and raw local test data are excluded from the repository.

After the form fix, the affected three-role Chrome workflow passed in 6.9 seconds, including an assertion that the first email entry remained intact. The saved profile, queue, approved case and payment receipt are included in the screenshot inventory. The mobile and live Grafana checks were already passing.

**Clean local checkout passed.** Commit `038a998` was cloned with no working-tree files copied. The clone generated its own RSA keys and credentials and started all eleven Compose components on separate loopback ports and fresh volumes. The API runner verified the complete repayment journey and the portal proxy returned the catalogue. The isolated containers were stopped afterwards. The original demo stack remains available. This establishes reproducibility for that revision. Subsequent onboarding and monitoring changes did not receive a fresh-clone run in this pass.

The host-side Maven build, npm build and tests were exercised. The optional all-host seven-JVM launch sequence and AMD64 deployment were not separately exercised. The verified reviewer path is Docker Compose on ARM64.

## Admin-created officers
The targeted Chrome test in `frontend/angular-app/e2e/officer-onboarding.spec.ts` passed against the running Compose stack. It created an officer through the admin form, signed in with the supplied email and password, approved one new case and rejected another. Both cases and their final history entries recorded the new officer's own ID. Requests without authentication or from customers and officers were denied. An existing customer email was rejected with 409 and a role override with 400. No prepared demo cases were used. An initial form-binding race was fixed before the passing run.
The five Angular unit tests passed, including mismatched-password validation and the creation request contract. Focused Auth Service and gateway Maven verification succeeded. The earlier 32-request Postman result refers to the collection before its two onboarding requests were added.
