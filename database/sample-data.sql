USE loanflow_product_db;
INSERT INTO loan_products (product_code, product_name, description, category, annual_interest_rate, min_amount, max_amount, min_tenure_months, max_tenure_months, active, reserved, created_at, updated_at) VALUES
('PERSONAL','Everyday Personal','An illustrative loan for planned personal expenses.','Personal Loan',12,10000,500000,3,60,1,0,UTC_TIMESTAMP(),UTC_TIMESTAMP()),
('EDUCATION','Learning Forward','An illustrative loan for courses and learning materials.','Education Loan',8,5000,1000000,3,120,1,0,UTC_TIMESTAMP(),UTC_TIMESTAMP()),
('HOME','Home Renewal','An illustrative loan for household improvements.','Home Improvement Loan',10,25000,2000000,6,180,1,0,UTC_TIMESTAMP(),UTC_TIMESTAMP());
