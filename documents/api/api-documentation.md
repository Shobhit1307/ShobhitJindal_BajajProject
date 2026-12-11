# Gateway, REST and Feign contracts
All public endpoints use /api/v1. An authenticated request sends an Authorization bearer token. CUSTOMER, LOAN_OFFICER and ADMIN are the only role scopes. Only the five explicit route predicates below are forwarded. Their IDs equal the lowercase service names. Paths are preserved. Internal, Eureka and Actuator paths have no discovery-generated proxy routes.

| Path predicate | Discovery destination |
|---|---|
| /api/v1/auth/** | lb://AUTH-SERVICE |
| /api/v1/customers/** | lb://CUSTOMER-SERVICE |
| /api/v1/loan-products/** | lb://LOAN-PRODUCT-SERVICE |
| /api/v1/applications/** | lb://LOAN-APPLICATION-SERVICE |
| /api/v1/loans/** | lb://LOAN-SERVICING-SERVICE |

The route source is backend/api-gateway/src/main/resources/application.properties under `spring.cloud.gateway.server.webflux.routes`. The gateway runs Netty. The five MVC services run Tomcat and use JPA. Spring Cloud LoadBalancer selects instances discovered by Eureka.

| Method | Suffix | Role | Purpose | Success | Body or query fields | Response |
|---|---|---|---|---|---|---|
| POST | /auth/register | Public | Create and immediately sign in a CUSTOMER | 201 | email, password | id, email, role, accessToken, expiresIn |
| POST | /auth/officers | Admin | Create an active loan officer with an unused email | 201 | email, password | id, email, role |
| POST | /auth/login | Public | Open a session | 200 | email, password | accessToken, role, expiresIn |
| GET | /customers/me | Customer | Read own profile | 200 | — | ProfileView |
| PUT | /customers/me | Customer | Create or update own profile | 200 | ProfileInput | ProfileView |
| GET | /customers/summary | Admin | List customer summaries | 200 | — | array of id, name, city, employmentType |
| GET | /loan-products | Public | Browse active products | 200 | q, category, page, size | ProductView[] |
| GET | /loan-products/{id} | Public | Read active terms | 200 | — | ProductView |
| GET | /loan-products/{id}/quote | Public | Calculate illustrative monthly EMI | 200 | amount, tenure | emi |
| GET | /loan-products/management/all | Admin | List active and inactive products | 200 | page | ProductView[] |
| POST | /loan-products | Admin | Create product | 201 | ProductInput | ProductView |
| PUT | /loan-products/{id} | Admin | Replace terms or change active status | 200 | ProductInput | ProductView |
| DELETE | /loan-products/{id} | Admin | Delete unused product | 204 | — | empty |
| POST | /applications | Customer | Submit after profile and terms checks | 201 | productId, amount, tenure | ApplicationView |
| GET | /applications | Authenticated | List own cases or staff queue | 200 | q, status, reviewed, page, size | ApplicationView[] |
| GET | /applications/stats | Officer, Admin | Count applications by status | 200 | — | object keyed by status |
| GET | /applications/{id} | Authenticated | Read visible case and history | 200 | — | application, history[] |
| POST | /applications/{id}/review | Officer | Start reviewing submitted case | 200 | — | ApplicationView |
| POST | /applications/{id}/approve | Officer | Record intent and activate | 200 or 202 | remarks | ApplicationView |
| POST | /applications/{id}/reject | Officer | Reject an under-review case | 200 | nonblank remarks | ApplicationView |
| POST | /applications/{id}/retry | Officer | Replay a pending activation | 200 or 202 | — | ApplicationView |
| GET | /loans | Customer | List own accounts | 200 | — | LoanView[] |
| GET | /loans/{id} | Customer | Read schedule and payments | 200 | — | loan, installments[], payments[] |
| POST | /loans/{id}/payments | Customer | Pay next installment in full | 200 | installmentId, amount, idempotencyKey | PaymentView |

The gateway itself handles **GET /api/v1/admin/monitoring** for ADMIN. It returns checkedAt, Prometheus reachability and per-service scrape status, and Grafana health. This local controller does not add a sixth business route. The snapshot is not cached. An upstream timeout is reported as unavailable rather than a healthy response for that tool.

Registration and login tokens both use a 1,800-second lifetime. Example registration request and abbreviated success response:
```json
{"email":"review-demo@example.test","password":"FictionalDemo123!"}
```
```json
{"id":42,"email":"review-demo@example.test","role":"CUSTOMER","accessToken":"<signed JWT>","expiresIn":1800}
```
**POST /api/v1/auth/officers** accepts the same two input fields from an authenticated admin. Its 201 response contains the new officer's ID, email and role. Existing emails return 409. The officer signs in separately.

## Internal service calls
The sole Feign caller is loan-application-service. Each interface has a discovery name and no URL. The interceptor adds X-Service-Token from the local environment and propagates X-Correlation-Id when available. The receiver checks the credential before performing a lookup or mutation. These paths are private to the service network.

| Feign client and destination | Internal contract | Response and failure behavior |
|---|---|---|
| ProfileClient → CUSTOMER-SERVICE | GET /internal/profiles/{signedUserId} | Returns id, userId, name, monthlyIncome and dateOfBirth. Missing profile becomes 422 on submission. |
| TermsClient → LOAN-PRODUCT-SERVICE | POST /internal/products/{id}/reserve?amount=30000&tenure=3 | Locks active product and checks amount and tenure. Returns frozen ProductView. Invalid limits become 422. Reservation persists if a later step fails. |
| ServicingClient → LOAN-SERVICING-SERVICE | PUT /internal/accounts/{applicationId} with userId, customerId, productId, productName, amount, annualInterestRate and tenure | Returns LoanView including id and applicationId. Replays use the same application key. Failure or ambiguous result leaves the durable decision pending and yields 202. |

All Feign clients use 2,000 ms connect and 4,500 ms read timeouts. Both automatic Feign retries and LoadBalancer retries are disabled. Unexpected dependency failures during submission return 503. No downstream exception body is passed through. Officers explicitly retry pending activations.

## Examples
For a full runnable example per workflow, import the Postman collection. The following requests use fictional data and assume an existing product with ID 1.

```json
{"productId":1,"amount":30000,"tenure":3}
```

A successful submission returns 201. Selected response fields are shown here.
```json
{"id":12,"status":"SUBMITTED","productName":"Everyday Personal","amount":30000,"annualInterestRate":12,"tenure":3}
```

Read GET /loans/{id} after activation. Copy the first unpaid installment ID and amount into the payment request. Use the same key only when replaying the same request.
```json
{"installmentId":1,"amount":10200.66,"idempotencyKey":"demo-payment-0001"}
```

Validation returns 400 with field messages. An example body is shown below. Depending on the security layer, 401 and 403 may have an empty body.
```json
{"type":"about:blank","title":"Bad Request","status":400,"detail":"Check the highlighted fields.","fields":{"email":"must be a well-formed email address"}}
```

Unknown body properties are rejected. Passwords must have 10–72 characters and fit the BCrypt 72-byte limit. Phone accepts 10–15 digits with an optional leading plus. Postal codes have six digits. Income and principal must be positive with at most two decimal places. Products allow annual interest from 0 to 60%, 1–360 months and ordered bounds. History remarks are limited to 500 characters. Foreign resources return 404. Duplicate email, protected deletion, invalid transitions and conflicting payment requests return 409. Educational eligibility failures return 422. List pages are zero-indexed, with size 1–100 where exposed. Cases sort by descending ID and products by name.
