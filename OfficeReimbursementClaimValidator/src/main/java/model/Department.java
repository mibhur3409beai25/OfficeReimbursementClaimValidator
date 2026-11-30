package model;

public class Department {
    private int deptId;
    private String name;

    public Department(int deptId, String name) {
        this.deptId = deptId;
        this.name = name;
    }

    public int getDeptId() { return deptId; }
    public void setDeptId(int deptId) { this.deptId = deptId; }
    public String getName() { return name; }

    @Override
    public String toString() {
        return deptId + " | " + name;
    }
}
