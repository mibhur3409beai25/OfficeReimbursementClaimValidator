package model;

import java.time.LocalDate;

public class Claim {
    private int claimId;
    private int empId;
    private int categoryId;
    private double amount;
    private LocalDate expenseDate;
    private String description;
    private String receiptRef;
    private ClaimStatus status = ClaimStatus.SUBMITTED;

    public Claim(int empId, int categoryId, double amount, LocalDate expenseDate,
                 String description, String receiptRef) {
        this.empId = empId;
        this.categoryId = categoryId;
        this.amount = amount;
        this.expenseDate = expenseDate;
        this.description = description;
        this.receiptRef = receiptRef;
    }

    public int getClaimId() { return claimId; }
    public void setClaimId(int claimId) { this.claimId = claimId; }
    public int getEmpId() { return empId; }
    public int getCategoryId() { return categoryId; }
    public double getAmount() { return amount; }
    public LocalDate getExpenseDate() { return expenseDate; }
    public String getDescription() { return description; }
    public String getReceiptRef() { return receiptRef; }
    public ClaimStatus getStatus() { return status; }
    public void setStatus(ClaimStatus status) { this.status = status; }

    @Override
    public String toString() {
        return String.format("Claim #%d | Employee %d | Category %d | %.2f | %s | %s | Receipt %s",
                claimId, empId, categoryId, amount, expenseDate, status, receiptRef);
    }
}
