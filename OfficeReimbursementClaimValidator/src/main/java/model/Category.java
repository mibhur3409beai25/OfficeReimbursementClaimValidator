package model;

public class Category {
    private int categoryId;
    private String name;
    private double claimLimit;

    public Category(int categoryId, String name, double claimLimit) {
        this.categoryId = categoryId;
        this.name = name;
        this.claimLimit = claimLimit;
    }

    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }
    public String getName() { return name; }
    public double getClaimLimit() { return claimLimit; }

    @Override
    public String toString() {
        return categoryId + " | " + name + " | Limit: " + String.format("%.2f", claimLimit);
    }
}
