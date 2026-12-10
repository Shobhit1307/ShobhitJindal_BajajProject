CREATE DATABASE IF NOT EXISTS loanflow_auth_db CHARACTER SET utf8mb4;
USE loanflow_auth_db;
CREATE TABLE users (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  email VARCHAR(254) NOT NULL,
  password_hash VARCHAR(100) NOT NULL,
  role VARCHAR(20) NOT NULL,
  account_status VARCHAR(12) NOT NULL,
  created_at DATETIME(6) NOT NULL,
  updated_at DATETIME(6) NOT NULL,
  UNIQUE(email)
) ENGINE=InnoDB;

CREATE DATABASE IF NOT EXISTS loanflow_customer_db CHARACTER SET utf8mb4;
USE loanflow_customer_db;
CREATE TABLE customers (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  first_name VARCHAR(80) NOT NULL,
  last_name VARCHAR(80) NOT NULL,
  date_of_birth DATE NOT NULL,
  phone VARCHAR(18) NOT NULL,
  address_line VARCHAR(200) NOT NULL,
  city VARCHAR(80) NOT NULL,
  state VARCHAR(80) NOT NULL,
  postal_code VARCHAR(12) NOT NULL,
  employment_type VARCHAR(60) NOT NULL,
  monthly_income DECIMAL(16,2) NOT NULL,
  created_at DATETIME(6) NOT NULL,
  updated_at DATETIME(6) NOT NULL,
  UNIQUE(user_id), CHECK(monthly_income > 0)
) ENGINE=InnoDB;

CREATE DATABASE IF NOT EXISTS loanflow_product_db CHARACTER SET utf8mb4;
USE loanflow_product_db;
CREATE TABLE loan_products (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  product_code VARCHAR(32) NOT NULL,
  product_name VARCHAR(120) NOT NULL,
  description VARCHAR(500) NOT NULL,
  category VARCHAR(40) NOT NULL,
  annual_interest_rate DECIMAL(7,4) NOT NULL,
  min_amount DECIMAL(16,2) NOT NULL,
  max_amount DECIMAL(16,2) NOT NULL,
  min_tenure_months INT NOT NULL,
  max_tenure_months INT NOT NULL,
  active BIT(1) NOT NULL,
  reserved BIT(1) NOT NULL,
  created_at DATETIME(6) NOT NULL,
  updated_at DATETIME(6) NOT NULL,
  UNIQUE(product_code), CHECK(min_amount > 0 AND max_amount >= min_amount), CHECK(annual_interest_rate BETWEEN 0 AND 60), CHECK(min_tenure_months >= 1 AND max_tenure_months BETWEEN min_tenure_months AND 360)
) ENGINE=InnoDB;

CREATE DATABASE IF NOT EXISTS loanflow_application_db CHARACTER SET utf8mb4;
USE loanflow_application_db;
CREATE TABLE loan_applications (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  application_number VARCHAR(50) NOT NULL,
  user_id BIGINT NOT NULL,
  customer_id BIGINT NOT NULL,
  product_id BIGINT NOT NULL,
  customer_name VARCHAR(162) NOT NULL,
  monthly_income DECIMAL(16,2) NOT NULL,
  product_name VARCHAR(120) NOT NULL,
  annual_interest_rate DECIMAL(7,4) NOT NULL,
  amount DECIMAL(16,2) NOT NULL,
  tenure INT NOT NULL,
  status VARCHAR(32) NOT NULL,
  reviewer_id BIGINT,
  remarks VARCHAR(500),
  account_id BIGINT,
  created_at DATETIME(6) NOT NULL,
  updated_at DATETIME(6) NOT NULL,
  UNIQUE(application_number), INDEX(user_id), INDEX(status), CHECK(amount > 0 AND tenure BETWEEN 1 AND 360)
) ENGINE=InnoDB;

CREATE DATABASE IF NOT EXISTS loanflow_application_db CHARACTER SET utf8mb4;
USE loanflow_application_db;
CREATE TABLE application_status_history (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  application_id BIGINT NOT NULL,
  status VARCHAR(32) NOT NULL,
  actor_id BIGINT NOT NULL,
  remarks VARCHAR(500),
  created_at DATETIME(6) NOT NULL,
  FOREIGN KEY(application_id) REFERENCES loan_applications(id), INDEX(application_id, id)
) ENGINE=InnoDB;

CREATE DATABASE IF NOT EXISTS loanflow_servicing_db CHARACTER SET utf8mb4;
USE loanflow_servicing_db;
CREATE TABLE loan_accounts (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  application_id BIGINT NOT NULL,
  account_number VARCHAR(50) NOT NULL,
  user_id BIGINT NOT NULL,
  customer_id BIGINT NOT NULL,
  product_id BIGINT NOT NULL,
  product_name VARCHAR(120) NOT NULL,
  principal DECIMAL(16,2) NOT NULL,
  annual_interest_rate DECIMAL(7,4) NOT NULL,
  tenure INT NOT NULL,
  emi DECIMAL(16,2) NOT NULL,
  outstanding DECIMAL(16,2) NOT NULL,
  status VARCHAR(12) NOT NULL,
  opened_on DATE NOT NULL,
  UNIQUE(application_id), UNIQUE(account_number), INDEX(user_id), CHECK(outstanding BETWEEN 0 AND principal)
) ENGINE=InnoDB;

CREATE DATABASE IF NOT EXISTS loanflow_servicing_db CHARACTER SET utf8mb4;
USE loanflow_servicing_db;
CREATE TABLE installments (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  loan_id BIGINT NOT NULL,
  installment_number INT NOT NULL,
  due_date DATE NOT NULL,
  principal_part DECIMAL(16,2) NOT NULL,
  interest_part DECIMAL(16,2) NOT NULL,
  amount DECIMAL(16,2) NOT NULL,
  paid BIT(1) NOT NULL,
  FOREIGN KEY(loan_id) REFERENCES loan_accounts(id), UNIQUE(loan_id, installment_number), UNIQUE(loan_id, id), CHECK(amount = principal_part + interest_part)
) ENGINE=InnoDB;

CREATE DATABASE IF NOT EXISTS loanflow_servicing_db CHARACTER SET utf8mb4;
USE loanflow_servicing_db;
CREATE TABLE payments (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  loan_id BIGINT NOT NULL,
  installment_id BIGINT NOT NULL,
  request_key VARCHAR(64) NOT NULL,
  reference VARCHAR(50) NOT NULL,
  amount DECIMAL(16,2) NOT NULL,
  paid_at DATETIME(6) NOT NULL,
  FOREIGN KEY(loan_id) REFERENCES loan_accounts(id), FOREIGN KEY(loan_id, installment_id) REFERENCES installments(loan_id, id), UNIQUE(installment_id), UNIQUE(reference), UNIQUE(loan_id, request_key)
) ENGINE=InnoDB;
