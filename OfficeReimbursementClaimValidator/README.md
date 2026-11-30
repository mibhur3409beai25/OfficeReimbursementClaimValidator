# Office Reimbursement Claim Validator (JAVA-P051)

A beginner-friendly, menu-driven Java console application based on the supplied prototype.

## Features
- Register departments, employees, and reimbursement categories.
- Submit claims with required-field, receipt-duplicate, category-limit, and expense-date validation.
- Enforce the workflow: `SUBMITTED -> UNDER_REVIEW -> APPROVED/REJECTED -> REIMBURSED`.
- Generate employee statements, department expense summaries, and pending reimbursement reports.
- Persist data in MySQL through JDBC.
- Demonstrate OOP, `ArrayList`, `HashMap`, custom exceptions, JDBC, and Stream API.

## Requirements
- JDK 8 or newer (JDK 11/17 recommended)
- MySQL Server
- MySQL Connector/J 8.x or newer

## Setup
1. Create a MySQL database and tables by running `database/schema.sql` in MySQL Workbench.
2. Open `src/main/java/util/DBConnection.java` and set your local MySQL username and password.
3. Add MySQL Connector/J to the project's classpath.
4. Compile and run `app.Main`.

### Example commands (from the project root)
```bash
javac -cp "lib/mysql-connector-j.jar" -d out $(find src/main/java -name "*.java")
java -cp "out:lib/mysql-connector-j.jar" app.Main
```
On Windows, replace `:` in the runtime classpath with `;`. If compiling in an IDE, add the Connector/J JAR as a project library and mark `src/main/java` as the source folder.

The project intentionally does not include database credentials or a JDBC driver JAR. Keep your own credentials private.

## Suggested demo sequence
1. Register a department, employee, and category.
2. Submit a valid claim and note its generated claim ID.
3. Try submitting the same employee/receipt reference again.
4. Move the claim through review and approval, then reimburse it.
5. Run the employee, department, and pending reports.

## Viva notes
- **OOP:** model classes represent real entities; private fields and getters/setters demonstrate encapsulation.
- **Abstraction:** services contain business rules; DAO classes contain SQL and JDBC details.
- **Inheritance/polymorphism:** custom exceptions extend `ClaimException`; one catch block handles all business-rule exceptions.
- **ArrayList:** keeps claims in memory for reports.
- **HashMap:** indexes categories and employee/receipt pairs for quick lookups.
- **JDBC:** `Connection`, `PreparedStatement`, and `ResultSet` persist and retrieve records.
- **Stream API:** filters, sorts, groups, and totals claims for reports.
- **Enum:** `ClaimStatus` owns the permitted status transitions.

## Scope notes
- A claim's receipt reference must be unique for that employee.
- Expense dates must be today or within the previous 30 days.
- The application records reimbursement status; it does not make bank payments.
- This is a college prototype, not a production accounting system.
