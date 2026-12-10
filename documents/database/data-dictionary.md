# Data dictionary

All IDs are BIGINT identity keys. Times are UTC except contractual calendar dates.

## loanflow_auth_db.users

| Column | Storage | Required |
|---|---|---|
| id | BIGINT | yes |
| email | VARCHAR(254) | yes |
| password_hash | VARCHAR(100) | yes |
| role | VARCHAR(20) | yes |
| account_status | VARCHAR(12) | yes |
| created_at | DATETIME(6) | yes |
| updated_at | DATETIME(6) | yes |

Integrity rules: `UNIQUE(email)`.

## loanflow_customer_db.customers

| Column | Storage | Required |
|---|---|---|
| id | BIGINT | yes |
| user_id | BIGINT | yes |
| first_name | VARCHAR(80) | yes |
| last_name | VARCHAR(80) | yes |
| date_of_birth | DATE | yes |
| phone | VARCHAR(18) | yes |
| address_line | VARCHAR(200) | yes |
| city | VARCHAR(80) | yes |
| state | VARCHAR(80) | yes |
| postal_code | VARCHAR(12) | yes |
| employment_type | VARCHAR(60) | yes |
| monthly_income | DECIMAL(16,2) | yes |
| created_at | DATETIME(6) | yes |
| updated_at | DATETIME(6) | yes |

Integrity rules: `UNIQUE(user_id), CHECK(monthly_income > 0)`.

## loanflow_product_db.loan_products

| Column | Storage | Required |
|---|---|---|
| id | BIGINT | yes |
| product_code | VARCHAR(32) | yes |
| product_name | VARCHAR(120) | yes |
| description | VARCHAR(500) | yes |
| category | VARCHAR(40) | yes |
| annual_interest_rate | DECIMAL(7,4) | yes |
| min_amount | DECIMAL(16,2) | yes |
| max_amount | DECIMAL(16,2) | yes |
| min_tenure_months | INT | yes |
| max_tenure_months | INT | yes |
| active | BIT(1) | yes |
| reserved | BIT(1) | yes |
| created_at | DATETIME(6) | yes |
| updated_at | DATETIME(6) | yes |

Integrity rules: `UNIQUE(product_code), CHECK(min_amount > 0 AND max_amount >= min_amount), CHECK(annual_interest_rate BETWEEN 0 AND 60), CHECK(min_tenure_months >= 1 AND max_tenure_months BETWEEN min_tenure_months AND 360)`.

## loanflow_application_db.loan_applications

| Column | Storage | Required |
|---|---|---|
| id | BIGINT | yes |
| application_number | VARCHAR(50) | yes |
| user_id | BIGINT | yes |
| customer_id | BIGINT | yes |
| product_id | BIGINT | yes |
| customer_name | VARCHAR(162) | yes |
| monthly_income | DECIMAL(16,2) | yes |
| product_name | VARCHAR(120) | yes |
| annual_interest_rate | DECIMAL(7,4) | yes |
| amount | DECIMAL(16,2) | yes |
| tenure | INT | yes |
| status | VARCHAR(32) | yes |
| reviewer_id | BIGINT | no |
| remarks | VARCHAR(500) | no |
| account_id | BIGINT | no |
| created_at | DATETIME(6) | yes |
| updated_at | DATETIME(6) | yes |

Integrity rules: `UNIQUE(application_number), INDEX(user_id), INDEX(status), CHECK(amount > 0 AND tenure BETWEEN 1 AND 360)`.

## loanflow_application_db.application_status_history

| Column | Storage | Required |
|---|---|---|
| id | BIGINT | yes |
| application_id | BIGINT | yes |
| status | VARCHAR(32) | yes |
| actor_id | BIGINT | yes |
| remarks | VARCHAR(500) | no |
| created_at | DATETIME(6) | yes |

Integrity rules: `FOREIGN KEY(application_id) REFERENCES loan_applications(id), INDEX(application_id, id)`.

## loanflow_servicing_db.loan_accounts

| Column | Storage | Required |
|---|---|---|
| id | BIGINT | yes |
| application_id | BIGINT | yes |
| account_number | VARCHAR(50) | yes |
| user_id | BIGINT | yes |
| customer_id | BIGINT | yes |
| product_id | BIGINT | yes |
| product_name | VARCHAR(120) | yes |
| principal | DECIMAL(16,2) | yes |
| annual_interest_rate | DECIMAL(7,4) | yes |
| tenure | INT | yes |
| emi | DECIMAL(16,2) | yes |
| outstanding | DECIMAL(16,2) | yes |
| status | VARCHAR(12) | yes |
| opened_on | DATE | yes |

Integrity rules: `UNIQUE(application_id), UNIQUE(account_number), INDEX(user_id), CHECK(outstanding BETWEEN 0 AND principal)`.

## loanflow_servicing_db.installments

| Column | Storage | Required |
|---|---|---|
| id | BIGINT | yes |
| loan_id | BIGINT | yes |
| installment_number | INT | yes |
| due_date | DATE | yes |
| principal_part | DECIMAL(16,2) | yes |
| interest_part | DECIMAL(16,2) | yes |
| amount | DECIMAL(16,2) | yes |
| paid | BIT(1) | yes |

Integrity rules: `FOREIGN KEY(loan_id) REFERENCES loan_accounts(id), UNIQUE(loan_id, installment_number), UNIQUE(loan_id, id), CHECK(amount = principal_part + interest_part)`.

## loanflow_servicing_db.payments

| Column | Storage | Required |
|---|---|---|
| id | BIGINT | yes |
| loan_id | BIGINT | yes |
| installment_id | BIGINT | yes |
| request_key | VARCHAR(64) | yes |
| reference | VARCHAR(50) | yes |
| amount | DECIMAL(16,2) | yes |
| paid_at | DATETIME(6) | yes |

Integrity rules: `FOREIGN KEY(loan_id) REFERENCES loan_accounts(id), FOREIGN KEY(loan_id, installment_id) REFERENCES installments(loan_id, id), UNIQUE(installment_id), UNIQUE(reference), UNIQUE(loan_id, request_key)`.

## Field semantics
Surrogate id identifies a single row in its owning service. user_id is the signed Auth subject. customer_id, product_id and application_id in downstream services refer to upstream records without cross-schema foreign keys. account_id on an application is populated only after activation confirmation. reviewer_id identifies the officer who recorded the decision; actor_id identifies the author of a history entry. created_at, updated_at and paid_at use UTC. opened_on and due_date follow the India calendar.
monthly_income, amount, outstanding, emi, principal_part and interest_part are illustrative rupee values. annual_interest_rate is an annual percentage, not a fraction. reserved permanently disables product deletion. A payment request_key is unique within one loan. reference identifies a simulated receipt. Installment numbers start at 1, paid records are immutable, and an unpaid row becomes overdue only after its due date.
