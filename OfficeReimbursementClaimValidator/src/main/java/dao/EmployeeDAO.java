package dao;

import model.Employee;
import util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EmployeeDAO {
    public void insert(Employee employee) throws SQLException {
        String sql = "INSERT INTO employee(name, dept_id) VALUES (?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, employee.getName());
            ps.setInt(2, employee.getDeptId());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) employee.setEmpId(rs.getInt(1));
            }
        }
    }

    public List<Employee> findAll() throws SQLException {
        List<Employee> list = new ArrayList<>();
        String sql = "SELECT e.emp_id, e.name, e.dept_id, d.name AS department_name " +
                     "FROM employee e JOIN department d ON e.dept_id=d.dept_id ORDER BY e.emp_id";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Employee e = new Employee(rs.getInt("emp_id"), rs.getString("name"), rs.getInt("dept_id"));
                e.setDepartmentName(rs.getString("department_name"));
                list.add(e);
            }
        }
        return list;
    }

    public boolean exists(int id) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT 1 FROM employee WHERE emp_id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }
}
