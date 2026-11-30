package service;

import model.*;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ReportService {
    private final ClaimService claimService;
    private final EmployeeService employeeService;

    public ReportService(ClaimService claimService, EmployeeService employeeService) {
        this.claimService = claimService;
        this.employeeService = employeeService;
    }

    public List<Claim> employeeStatement(int empId) {
        return claimService.getClaims().stream()
                .filter(c -> c.getEmpId() == empId)
                .sorted(Comparator.comparing(Claim::getExpenseDate))
                .collect(Collectors.toList());
    }

    public Map<String, Double> departmentExpenses() throws Exception {
        Map<Integer, String> departmentByEmployee = employeeService.list().stream()
                .collect(Collectors.toMap(Employee::getEmpId, Employee::getDepartmentName));
        return claimService.getClaims().stream()
                .filter(c -> c.getStatus() == ClaimStatus.APPROVED || c.getStatus() == ClaimStatus.REIMBURSED)
                .collect(Collectors.groupingBy(
                        c -> departmentByEmployee.getOrDefault(c.getEmpId(), "Unknown department"),
                        Collectors.summingDouble(Claim::getAmount)));
    }

    public List<Claim> pendingReport() {
        return claimService.getClaims().stream()
                .filter(c -> c.getStatus() == ClaimStatus.APPROVED)
                .sorted(Comparator.comparing(Claim::getExpenseDate))
                .collect(Collectors.toList());
    }

    public double pendingAmount() {
        return pendingReport().stream().mapToDouble(Claim::getAmount).sum();
    }
}
