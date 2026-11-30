package dao;

import model.Category;
import util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CategoryDAO {
    public void insert(Category category) throws SQLException {
        String sql = "INSERT INTO category(name, claim_limit) VALUES (?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, category.getName());
            ps.setDouble(2, category.getClaimLimit());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) category.setCategoryId(rs.getInt(1));
            }
        }
    }

    public List<Category> findAll() throws SQLException {
        List<Category> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT category_id, name, claim_limit FROM category ORDER BY category_id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(new Category(rs.getInt("category_id"),
                    rs.getString("name"), rs.getDouble("claim_limit")));
        }
        return list;
    }

    public Category findById(int id) throws SQLException {
        String sql = "SELECT category_id, name, claim_limit FROM category WHERE category_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return new Category(rs.getInt("category_id"),
                        rs.getString("name"), rs.getDouble("claim_limit"));
            }
        }
        return null;
    }
}
