package model;

public class Employee {
    private int empId;
    private String name;
    private int deptId;
    private String departmentName;

    public Employee(int empId, String name, int deptId) {
        this.empId = empId;
        this.name = name;
        this.deptId = deptId;
    }

    public int getEmpId() { return empId; }
    public void setEmpId(int empId) { this.empId = empId; }
    public String getName() { return name; }
    public int getDeptId() { return deptId; }
    public String getDepartmentName() { return departmentName; }
    public void setDepartmentName(String departmentName) { this.departmentName = departmentName; }

    @Override
    public String toString() {
        String dept = departmentName == null ? String.valueOf(deptId) : departmentName;
        return empId + " | " + name + " | Department: " + dept;
    }
}
