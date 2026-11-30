package service;

import dao.ClaimDAO;
import exception.*;
import model.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ClaimService {
    private final ClaimDAO claimDAO = new ClaimDAO();
    private final EmployeeService employeeService;
    private final CategoryService categoryService;
    private final List<Claim> claims = new ArrayList<>();
    private final Map<String, Claim> claimIndex = new HashMap<>();

    public ClaimService(EmployeeService employeeService, CategoryService categoryService) {
        this.employeeService = employeeService;
        this.categoryService = categoryService;
    }

    public void loadFromDatabase() throws SQLException {
        claims.clear();
        claimIndex.clear();
        claims.addAll(claimDAO.findAll());
        for (Claim c : claims) claimIndex.put(makeKey(c.getEmpId(), c.getReceiptRef()), c);
    }

    private String makeKey(int empId, String receiptRef) {
        return empId + "#" + receiptRef.trim().toLowerCase();
    }

    public void validate(Claim c) throws ClaimException, SQLException {
        if (c == null || c.getAmount() <= 0 || c.getExpenseDate() == null ||
                c.getDescription() == null || c.getDescription().trim().isEmpty() ||
                c.getReceiptRef() == null || c.getReceiptRef().trim().isEmpty()) {
            throw new MissingDetailsException("Amount, date, description and receipt reference are required.");
        }
        if (!employeeService.exists(c.getEmpId()))
            throw new MissingDetailsException("Employee ID does not exist.");
        Category category = categoryService.find(c.getCategoryId());
        if (category == null) throw new MissingDetailsException("Unknown reimbursement category.");
        LocalDate today = LocalDate.now();
        if (c.getExpenseDate().isAfter(today) || c.getExpenseDate().isBefore(today.minusDays(30)))
            throw new InvalidExpenseDateException("Expense date must be today or within the previous 30 days.");
        if (c.getAmount() > category.getClaimLimit())
            throw new LimitExceededException("Category limit is " + category.getClaimLimit() + ".");
        if (claimIndex.containsKey(makeKey(c.getEmpId(), c.getReceiptRef())))
            throw new DuplicateClaimException("This receipt reference was already claimed by this employee.");
    }

    public Claim submitClaim(Claim c) throws ClaimException, SQLException {
        validate(c);
        claimDAO.insert(c); // Save first; only index after database success.
        claims.add(c);
        claimIndex.put(makeKey(c.getEmpId(), c.getReceiptRef()), c);
        return c;
    }

    public void moveClaim(int claimId, ClaimStatus next)
            throws ClaimException, SQLException {
        Claim claim = findById(claimId);
        if (claim == null) throw new MissingDetailsException("Claim ID not found.");
        if (!claim.getStatus().canMoveTo(next))
            throw new InvalidStatusTransitionException("Cannot move from " + claim.getStatus() + " to " + next + ".");
        claimDAO.updateStatus(claimId, next);
        claim.setStatus(next);
    }

    public Claim findById(int claimId) {
        for (Claim c : claims) if (c.getClaimId() == claimId) return c;
        return null;
    }

    public List<Claim> getClaims() { return new ArrayList<>(claims); }
}
