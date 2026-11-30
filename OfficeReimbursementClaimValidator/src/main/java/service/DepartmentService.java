package service;

import dao.DepartmentDAO;
import model.Department;
import java.sql.SQLException;
import java.util.List;

public class DepartmentService {
    private final DepartmentDAO dao = new DepartmentDAO();

    public Department register(String name) throws SQLException {
        if (name == null || name.trim().isEmpty()) throw new IllegalArgumentException("Department name is required.");
        Department d = new Department(0, name.trim());
        dao.insert(d);
        return d;
    }

    public List<Department> list() throws SQLException { return dao.findAll(); }
    public boolean exists(int id) throws SQLException { return dao.exists(id); }
}
