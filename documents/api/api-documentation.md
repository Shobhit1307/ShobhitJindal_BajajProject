# HTTP contracts
Base path /api/v1. Auth owns /auth, customer owns /customers, product owns /loan-products, application owns /applications and servicing owns /loans. Public registration always creates a CUSTOMER. Use bearer authentication for protected routes. The domain services enforce role and resource ownership.
Internal calls from the application service use /internal/profiles/{id}, /internal/products/{id}/reserve and /internal/accounts/{id}. A shared local service credential protects those paths.
