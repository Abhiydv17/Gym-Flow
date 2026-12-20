package com.gymflow.dao;

import com.gymflow.model.Plan;
import com.gymflow.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * All database operations for the membership plans table.
 */
public class PlanDAO {

    private Plan mapRow(ResultSet rs) throws SQLException {
        Plan p = new Plan();
        p.setId(rs.getInt("id"));
        p.setName(rs.getString("name"));
        p.setDurationMonths(rs.getInt("duration_months"));
        p.setPrice(rs.getDouble("price"));
        p.setDescription(rs.getString("description"));
        return p;
    }

    public List<Plan> getAllPlans() {
        List<Plan> list = new ArrayList<>();
        String sql = "SELECT * FROM plans ORDER BY duration_months";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public Plan getPlanById(int id) {
        String sql = "SELECT * FROM plans WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean addPlan(Plan plan) {
        String sql = "INSERT INTO plans (name, duration_months, price, description) VALUES (?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, plan.getName());
            ps.setInt(2, plan.getDurationMonths());
            ps.setDouble(3, plan.getPrice());
            ps.setString(4, plan.getDescription());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updatePlan(Plan plan) {
        String sql = "UPDATE plans SET name = ?, duration_months = ?, price = ?, description = ? WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, plan.getName());
            ps.setInt(2, plan.getDurationMonths());
            ps.setDouble(3, plan.getPrice());
            ps.setString(4, plan.getDescription());
            ps.setInt(5, plan.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deletePlan(int id) {
        String sql = "DELETE FROM plans WHERE id = ?";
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
