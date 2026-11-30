package dao;

import model.Claim;
import model.ClaimStatus;
import util.DBConnection;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ClaimDAO {
    public void insert(Claim claim) throws SQLException {
        String sql = "INSERT INTO claim(emp_id, category_id, amount, expense_date, description, receipt_ref, status) " +
                     "VALUES (?,?,?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, claim.getEmpId());
            ps.setInt(2, claim.getCategoryId());
            ps.setDouble(3, claim.getAmount());
            ps.setDate(4, Date.valueOf(claim.getExpenseDate()));
            ps.setString(5, claim.getDescription());
            ps.setString(6, claim.getReceiptRef());
            ps.setString(7, claim.getStatus().name());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) claim.setClaimId(rs.getInt(1));
            }
        }
    }

    public void updateStatus(int claimId, ClaimStatus status) throws SQLException {
        String sql = "UPDATE claim SET status=? WHERE claim_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setInt(2, claimId);
            if (ps.executeUpdate() == 0) throw new SQLException("Claim ID not found: " + claimId);
        }
    }

    public List<Claim> findAll() throws SQLException {
        List<Claim> list = new ArrayList<>();
        String sql = "SELECT claim_id, emp_id, category_id, amount, expense_date, description, receipt_ref, status " +
                     "FROM claim ORDER BY claim_id";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Claim c = new Claim(rs.getInt("emp_id"), rs.getInt("category_id"),
                        rs.getDouble("amount"), rs.getDate("expense_date").toLocalDate(),
                        rs.getString("description"), rs.getString("receipt_ref"));
                c.setClaimId(rs.getInt("claim_id"));
                c.setStatus(ClaimStatus.valueOf(rs.getString("status")));
                list.add(c);
            }
        }
        return list;
    }
}
