# Workflow sequences

## Registration and profile
```mermaid
sequenceDiagram
    Browser->>Auth: POST register through gateway
    Auth->>Auth: Hash password and commit CUSTOMER identity
    Auth-->>Browser: 201 with customer ID, role and signed JWT
    Browser->>Browser: Save session and open profile completion
    Browser->>Customer: PUT customers/me with JWT
    Customer->>Customer: Upsert profile for signed subject
```

## Sign in
```mermaid
sequenceDiagram
    Browser->>Auth: POST login via gateway
    Auth->>Auth: Verify BCrypt and active status
    Auth-->>Browser: Signed 30 minute JWT and role
```

## Submit an application
```mermaid
sequenceDiagram
    Browser->>Application: POST applications via gateway
    Application->>Customer: ProfileClient.find
    Application->>Product: TermsClient.reserve
    Product->>Product: Lock and freeze deletion
    Application->>Application: Check EMI and commit snapshots plus history
    Application-->>Browser: 201 SUBMITTED
```

## Approval and activation
```mermaid
sequenceDiagram
    Officer->>Application: Start review and approve via gateway
    Application->>Application: Commit pending state and history
    Application->>Servicing: PUT internal/accounts/applicationId
    Servicing->>Servicing: Commit account and schedule
    Servicing-->>Application: Confirm account and application ID
    Application->>Application: Commit APPROVED and history
```

## Simulated payment
```mermaid
sequenceDiagram
    Browser->>Servicing: POST loans/id/payments via gateway
    Servicing->>Servicing: Verify owner and lock account
    Servicing->>Servicing: Check replay key and next installment
    Servicing->>Servicing: Commit payment and reduce balance
    Servicing-->>Browser: Simulated receipt
```

## Failed activation and retry
```mermaid
sequenceDiagram
    Application->>Servicing: Request account
    Servicing--xApplication: Timeout or unavailable
    Application-->>Officer: 202 pending activation
    Officer->>Application: POST retry via gateway
    Application->>Servicing: Same application ID
    Servicing-->>Application: Existing or newly created account
    Application->>Application: Confirm and commit APPROVED
```
