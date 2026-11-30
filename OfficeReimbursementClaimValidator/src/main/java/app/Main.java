package app;

import exception.ClaimException;
import model.*;
import service.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final DepartmentService departmentService = new DepartmentService();
    private static final EmployeeService employeeService = new EmployeeService();
    private static final CategoryService categoryService = new CategoryService();
    private static final ClaimService claimService = new ClaimService(employeeService, categoryService);
    private static final ReportService reportService = new ReportService(claimService, employeeService);

    public static void main(String[] args) {
        try {
            claimService.loadFromDatabase();
            System.out.println("Database connected. Existing claims loaded.");
            runMenu();
        } catch (SQLException e) {
            System.out.println("Could not connect to MySQL: " + e.getMessage());
            System.out.println("Check database/schema.sql and credentials in util/DBConnection.java.");
        } finally {
            scanner.close();
        }
    }

    private static void runMenu() {
        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Enter choice: ");
            try {
                switch (choice) {
                    case 1: registerDepartment(); break;
                    case 2: registerEmployee(); break;
                    case 3: registerCategory(); break;
                    case 4: submitClaim(); break;
                    case 5: moveClaim(); break;
                    case 6: printEmployeeStatement(); break;
                    case 7: printDepartmentReport(); break;
                    case 8: printPendingReport(); break;
                    case 9: listMasterData(); break;
                    case 0: running = false; System.out.println("Goodbye."); break;
                    default: System.out.println("Choose a listed menu option.");
                }
            } catch (ClaimException e) {
                System.out.println("CLAIM ERROR: " + e.getMessage());
            } catch (SQLException e) {
                System.out.println("DATABASE ERROR: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("ERROR: " + e.getMessage());
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n===== OFFICE REIMBURSEMENT CLAIM VALIDATOR =====");
        System.out.println("1. Register Department");
        System.out.println("2. Register Employee");
        System.out.println("3. Register Reimbursement Category");
        System.out.println("4. Submit Claim");
        System.out.println("5. Move Claim to Next Stage");
        System.out.println("6. Employee Claim Statement");
        System.out.println("7. Department Expense Report");
        System.out.println("8. Pending Reimbursement Report");
        System.out.println("9. List Departments, Employees and Categories");
        System.out.println("0. Exit");
    }

    private static void registerDepartment() throws SQLException {
        Department d = departmentService.register(readLine("Department name: "));
        System.out.println("Registered: " + d);
    }

    private static void registerEmployee() throws SQLException {
        showDepartments();
        String name = readLine("Employee name: ");
        int deptId = readInt("Department ID: ");
        if (!departmentService.exists(deptId)) {
            System.out.println("Department ID does not exist.");
            return;
        }
        System.out.println("Registered: " + employeeService.register(name, deptId));
    }

    private static void registerCategory() throws SQLException {
        String name = readLine("Category name: ");
        double limit = readDouble("Maximum amount per claim: ");
        System.out.println("Registered: " + categoryService.register(name, limit));
    }

    private static void submitClaim() throws ClaimException, SQLException {
        showEmployees();
        showCategories();
        int empId = readInt("Employee ID: ");
        int categoryId = readInt("Category ID: ");
        double amount = readDouble("Amount: ");
        LocalDate date = LocalDate.parse(readLine("Expense date (yyyy-mm-dd): "));
        String description = readLine("Description: ");
        String receipt = readLine("Receipt reference: ");
        Claim claim = new Claim(empId, categoryId, amount, date, description, receipt);
        claimService.submitClaim(claim);
        System.out.println("Claim submitted. ID: " + claim.getClaimId() + ", status: " + claim.getStatus());
    }

    private static void moveClaim() throws ClaimException, SQLException {
        int id = readInt("Claim ID: ");
        System.out.println("1. UNDER_REVIEW  2. APPROVED  3. REJECTED  4. REIMBURSED");
        int option = readInt("Next status: ");
        ClaimStatus next;
        switch (option) {
            case 1: next = ClaimStatus.UNDER_REVIEW; break;
            case 2: next = ClaimStatus.APPROVED; break;
            case 3: next = ClaimStatus.REJECTED; break;
            case 4: next = ClaimStatus.REIMBURSED; break;
            default: System.out.println("Invalid status choice."); return;
        }
        claimService.moveClaim(id, next);
        System.out.println("Claim status updated to " + next + ".");
    }

    private static void printEmployeeStatement() {
        int empId = readInt("Employee ID: ");
        List<Claim> claims = reportService.employeeStatement(empId);
        if (claims.isEmpty()) System.out.println("No claims found.");
        else claims.forEach(System.out::println);
    }

    private static void printDepartmentReport() throws Exception {
        Map<String, Double> totals = reportService.departmentExpenses();
        if (totals.isEmpty()) System.out.println("No approved or reimbursed expenses.");
        totals.forEach((department, total) ->
                System.out.printf("%s : %.2f%n", department, total));
    }

    private static void printPendingReport() {
        List<Claim> pending = reportService.pendingReport();
        if (pending.isEmpty()) System.out.println("No claims are waiting for reimbursement.");
        else pending.forEach(System.out::println);
        System.out.printf("Total pending reimbursement: %.2f%n", reportService.pendingAmount());
    }

    private static void listMasterData() throws SQLException {
        showDepartments();
        showEmployees();
        showCategories();
    }

    private static void showDepartments() throws SQLException {
        System.out.println("-- Departments --");
        List<Department> list = departmentService.list();
        if (list.isEmpty()) System.out.println("(none)");
        else list.forEach(System.out::println);
    }

    private static void showEmployees() throws SQLException {
        System.out.println("-- Employees --");
        List<Employee> list = employeeService.list();
        if (list.isEmpty()) System.out.println("(none)");
        else list.forEach(System.out::println);
    }

    private static void showCategories() throws SQLException {
        System.out.println("-- Categories --");
        List<Category> list = categoryService.list();
        if (list.isEmpty()) System.out.println("(none)");
        else list.forEach(System.out::println);
    }

    private static String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private static int readInt(String prompt) {
        while (true) {
            try { return Integer.parseInt(readLine(prompt)); }
            catch (NumberFormatException e) { System.out.println("Enter a whole number."); }
        }
    }

    private static double readDouble(String prompt) {
        while (true) {
            try { return Double.parseDouble(readLine(prompt)); }
            catch (NumberFormatException e) { System.out.println("Enter a valid amount."); }
        }
    }
}
