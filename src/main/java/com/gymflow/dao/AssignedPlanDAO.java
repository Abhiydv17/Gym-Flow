package com.gymflow.dao;

import com.gymflow.model.AssignedPlan;
import com.gymflow.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Workout plans and diet plans assigned to members.
 * Both live in parallel tables with the same shape; the "kind"
 * parameter selects which one ("workout" or "diet").
 */
public class AssignedPlanDAO {

    private String tableFor(String kind) {
        return "diet".equals(kind) ? "diet_plans" : "workout_plans";
    }

    private AssignedPlan mapRow(ResultSet rs) throws SQLException {
        AssignedPlan p = new AssignedPlan();
        p.setId(rs.getInt("id"));
        p.setMemberId(rs.getInt("member_id"));
        p.setMemberName(rs.getString("member_name"));
        int trainerId = rs.getInt("trainer_id");
        p.setTrainerId(rs.wasNull() ? null : trainerId);
        p.setTrainerName(rs.getString("trainer_name"));
        p.setTitle(rs.getString("title"));
        p.setDetails(rs.getString("details"));
        p.setCreatedAt(rs.getTimestamp("created_at"));
        return p;
    }

    public boolean addPlan(String kind, int memberId, Integer trainerId, String title, String details) {
        String sql = "INSERT INTO " + tableFor(kind) + " (member_id, trainer_id, title, details) VALUES (?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, memberId);
            if (trainerId == null) ps.setNull(2, java.sql.Types.INTEGER); else ps.setInt(2, trainerId);
            ps.setString(3, title);
            ps.setString(4, details);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<AssignedPlan> getPlansForMember(String kind, int memberId) {
        List<AssignedPlan> list = new ArrayList<>();
        String sql = "SELECT p.*, u.name AS member_name, t.name AS trainer_name FROM " + tableFor(kind) + " p "
                + "JOIN users u ON u.id = p.member_id LEFT JOIN users t ON t.id = p.trainer_id "
                + "WHERE p.member_id = ? ORDER BY p.created_at DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, memberId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean deletePlan(String kind, int id) {
        String sql = "DELETE FROM " + tableFor(kind) + " WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
