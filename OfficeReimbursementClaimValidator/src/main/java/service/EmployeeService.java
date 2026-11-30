package service;

import dao.EmployeeDAO;
import model.Employee;
import java.sql.SQLException;
import java.util.List;

public class EmployeeService {
    private final EmployeeDAO dao = new EmployeeDAO();

    public Employee register(String name, int deptId) throws SQLException {
        if (name == null || name.trim().isEmpty()) throw new IllegalArgumentException("Employee name is required.");
        Employee e = new Employee(0, name.trim(), deptId);
        dao.insert(e);
        return e;
    }

    public List<Employee> list() throws SQLException { return dao.findAll(); }
    public boolean exists(int id) throws SQLException { return dao.exists(id); }
}
