package dao;

import model.Department;
import util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DepartmentDAO {
    public void insert(Department department) throws SQLException {
        String sql = "INSERT INTO department(name) VALUES (?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, department.getName());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) department.setDeptId(rs.getInt(1));
            }
        }
    }

    public List<Department> findAll() throws SQLException {
        List<Department> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT dept_id, name FROM department ORDER BY dept_id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(new Department(rs.getInt("dept_id"), rs.getString("name")));
        }
        return list;
    }

    public boolean exists(int id) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT 1 FROM department WHERE dept_id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }
}
