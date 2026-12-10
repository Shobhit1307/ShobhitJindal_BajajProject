# Entity relationships
```mermaid
erDiagram
 USERS ||--o| CUSTOMERS : "logical user ID"
 CUSTOMERS ||--o{ LOAN_APPLICATIONS : "logical profile ID"
 LOAN_PRODUCTS ||--o{ LOAN_APPLICATIONS : "logical reserved terms"
 LOAN_APPLICATIONS ||--|{ APPLICATION_STATUS_HISTORY : "local FK"
 LOAN_APPLICATIONS ||--o| LOAN_ACCOUNTS : "unique logical application ID"
 LOAN_ACCOUNTS ||--|{ INSTALLMENTS : "local FK"
 LOAN_ACCOUNTS ||--o{ PAYMENTS : "local FK"
 INSTALLMENTS ||--o| PAYMENTS : "unique local installment FK"
```
Only relationships marked local have physical foreign keys. The composite payment foreign key makes the installment and account agree. User identity and application IDs are shared as logical references. A loan account has its own owner and terms for historical independence.

![Service boundaries and local relationships](er-diagram.svg)
