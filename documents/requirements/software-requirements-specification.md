# Software requirements specification
**Objective.** Demonstrate a traceable loan application, decision and simulated repayment using three authenticated roles. The system runs locally with generated credentials, fictional data, Docker and persistent MySQL volumes.

| ID | Requirement and acceptance criterion |
|---|---|
| FR-01 | A visitor can register only as CUSTOMER. A successful registration returns a signed session and opens profile completion. An admin can create a distinct officer login. Public and non-admin calls cannot create officers. |
| FR-02 | A customer can create or update one profile linked to their signed identity. Required fields are marked, employment type is selectable, and applying requires a complete profile. An update must survive refresh. |
| FR-03 | Visitors can filter active products and request an EMI estimate. Admins can create, edit, activate and deactivate products. Deleting a reserved product must fail. |
| FR-04 | Submission must verify age, income and active product limits, freeze the relevant terms and applicant details, and persist a SUBMITTED history entry. A customer sees only their own cases. |
| FR-05 | Officers may review submitted cases, approve under-review cases or reject them with remarks. Pending activation remains recoverable. Only confirmed account creation may produce APPROVED. |
| FR-06 | Activate one loan per application and create its entire schedule atomically. Accept only the next full installment, return the original receipt for an identical replay and close with zero principal. |
| FR-07 | Admins can view portfolio summaries and the monitoring snapshot. The monitoring view must report missing, stale or unavailable data without counting it as healthy. |
| NFR-01 | Enforce roles and ownership at backend boundaries. Hash passwords, validate JWTs, restrict database grants and exclude local credentials and signing keys from Git. |
| NFR-02 | Use bounded synchronous service calls, local transactions, row locks and unique keys. A timeout, concurrent retry or lost response must not create a second account or successful payment. |
| NFR-03 | Supply a reproducible Compose startup, SQL schema and sample data, test instructions, screenshots and technical documentation. Preserve committed business records across restart. |

## Business rules and assumptions
The applicant must be at least 18. Requested amount and duration must fall within the active product limits and EMI must be at most 40% of monthly income. Illustrative currency is INR. Schedules use reducing-balance interest, decimal arithmetic and an adjusted final payment. Due dates follow Asia/Kolkata. Early payment of the next full installment is allowed. Decision history identifies the acting user.

## Scope and exclusions
The customer, officer and administrator workflows above are in scope. Operators supply Docker resources, local ports and generated configuration. Real underwriting, identity verification, disbursement, payment processing, fees, partial payments, production availability and regulatory certification are outside the training project. Acceptance evidence and unverified items are recorded in the [execution report](../testing/test-execution-report.md).
