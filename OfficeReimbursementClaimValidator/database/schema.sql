CREATE DATABASE IF NOT EXISTS reimbursement_db;
USE reimbursement_db;

CREATE TABLE IF NOT EXISTS department (
    dept_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS employee (
    emp_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(80) NOT NULL,
    dept_id INT NOT NULL,
    CONSTRAINT fk_employee_department
        FOREIGN KEY (dept_id) REFERENCES department(dept_id)
);

CREATE TABLE IF NOT EXISTS category (
    category_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL UNIQUE,
    claim_limit DECIMAL(10,2) NOT NULL
);

CREATE TABLE IF NOT EXISTS claim (
    claim_id INT PRIMARY KEY AUTO_INCREMENT,
    emp_id INT NOT NULL,
    category_id INT NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    expense_date DATE NOT NULL,
    description VARCHAR(200) NOT NULL,
    receipt_ref VARCHAR(40) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'SUBMITTED',
    CONSTRAINT uq_employee_receipt UNIQUE (emp_id, receipt_ref),
    CONSTRAINT fk_claim_employee FOREIGN KEY (emp_id) REFERENCES employee(emp_id),
    CONSTRAINT fk_claim_category FOREIGN KEY (category_id) REFERENCES category(category_id)
);
