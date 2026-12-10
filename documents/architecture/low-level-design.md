# Implementation design
Each module has a Boot entry point, a properties file and its own package under `dev.loanflow`. Small modules keep package-private entities, DTO records and Spring beans together. Controllers parse input and delegate. Services implement business rules. Spring Data repositories own persistence and locking. Controllers return view records. MySQL schema validation runs on startup.

| Boundary | Main classes and decisions |
|---|---|
| Authentication | AuthController → IdentityService → IdentityRepository. BCrypt cost 12. A local RSA private key signs 30-minute JWTs. Spring Security validates the public key, token timestamps and role scope in the gateway and domain services. |
| Profile | ProfileService upserts by authenticated user ID. A unique constraint protects concurrent creation. The internal profile response omits address and phone. |
| Catalogue | ProductService locks one product for reservation, edits and deletion. A reservation permanently protects the product even if a later request fails. |
| Origination | ApplicationWorkflow coordinates Feign calls outside local transactions. ApplicationLedger locks one application for each transition and commits its history. Immutable snapshots preserve the name, income, product, principal, rate and tenure. |
| Repayment | ServicingService.ensure uses the unique application key during account creation. Schedule builds all rows in the same transaction. The loan row lock serializes payments. A key replay must match amount and installment. |
| UI | The Api service, bearer interceptor and route guard provide session-aware HTTP access. Each route shows records from the gateway. Authorization is enforced again on the server. |

## State changes
```mermaid
stateDiagram-v2
 [*] --> SUBMITTED
 SUBMITTED --> UNDER_REVIEW
 UNDER_REVIEW --> REJECTED
 UNDER_REVIEW --> APPROVED_PENDING_ACTIVATION
 APPROVED_PENDING_ACTIVATION --> APPROVED_PENDING_ACTIVATION: unavailable or uncertain
 APPROVED_PENDING_ACTIVATION --> APPROVED: account confirmed
```
An adult applicant must have an active product within its amount and tenure bounds. The estimated EMI must be at most 40% of snapshotted monthly income. These are fictional training rules. The authenticated officer can review any case. The history identifies each actor. Customer and loan resources are scoped to the signed subject. A foreign ID is reported as missing.

## Financial rules
Use DECIMAL128 intermediate arithmetic, monthly rate = annual percentage / 1200, and HALF_UP to two decimals. For positive rates the level monthly installment equals P × r × (1+r)^n / ((1+r)^n − 1). At zero rate use P/n. Round each month's interest from remaining principal. The last installment clears the exact residual principal. Preserve at least one paisa per remaining installment. Calendar dates use Asia/Kolkata. The nth due date is opening date plus n months, clamped to the target month's last day. Unpaid installments before today are overdue. The UI requests the authoritative quote from the product API.
