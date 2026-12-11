# LoanFlow project overview
**Participant:** Shobhit Jindal. **Deliverable:** an individual full-stack training project for Bajaj Finance Limited. LoanFlow is a fictional educational application. Its rates, eligibility decisions and payments have no effect on a real account.

## Problem and objectives
A customer needs to know which terms they applied for, who reviewed the case, and how much principal remains after a payment. A reviewer needs to show that the same case survives a service outage and that a repeated payment cannot reduce the balance twice. LoanFlow demonstrates both journeys with an Angular portal, service-owned MySQL data and observable APIs.

| Actor | Starts with | Successful outcome |
|---|---|---|
| Customer | A unique email, a password and fictional profile details | Compares product terms, submits an eligible application, sees the decision history and repays an approved account |
| Loan officer | A provisioned login and a submitted case | Reviews the historical applicant and terms, records a decision under their own identity and retries pending activation if necessary |
| Administrator | The locally provisioned administrator login | Creates officer accounts, maintains the catalogue, inspects customer and application summaries and checks service health |

## Demonstration boundary
The reviewer can use generated local credentials and a prepared sample customer, or register a new one. One product can be created, searched, updated, deactivated and deleted while unused. A separate case demonstrates why referenced products must remain available for historical interpretation. All database writes go through the owning service.

The [software requirements specification](software-requirements-specification.md) defines acceptance criteria. The [traceability matrix](requirements-traceability-matrix.md) connects those criteria to implementation and verification. The [demo guide](../demo-guide.md) gives reproducible inputs.
