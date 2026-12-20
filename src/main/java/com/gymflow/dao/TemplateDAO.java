package com.gymflow.dao;

import com.gymflow.model.PlanTemplate;
import com.gymflow.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Ready-made workout + diet plan templates, one per fitness goal.
 * AUTOMATION: assigning a template copies it into the member's own
 * workout plan and diet plan in a single click.
 */
public class TemplateDAO {

    private PlanTemplate mapRow(ResultSet rs) throws SQLException {
        PlanTemplate t = new PlanTemplate();
        t.setId(rs.getInt("id"));
        t.setGoal(rs.getString("goal"));
        t.setWorkoutTitle(rs.getString("workout_title"));
        t.setWorkoutDetails(rs.getString("workout_details"));
        t.setDietTitle(rs.getString("diet_title"));
        t.setDietDetails(rs.getString("diet_details"));
        return t;
    }

    public List<PlanTemplate> getAllTemplates() {
        List<PlanTemplate> list = new ArrayList<>();
        String sql = "SELECT * FROM plan_templates ORDER BY goal";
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

    /** The suggested template for a member's goal, or null if none matches. */
    public PlanTemplate getByGoal(String goal) {
        if (goal == null) return null;
        String sql = "SELECT * FROM plan_templates WHERE goal = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, goal);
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

    /** One-click assign: copies the template into the member's workout + diet plans. */
    public boolean assignTemplateToMember(PlanTemplate template, int memberId, int trainerId) {
        AssignedPlanDAO dao = new AssignedPlanDAO();
        boolean w = dao.addPlan("workout", memberId, trainerId, template.getWorkoutTitle(), template.getWorkoutDetails());
        boolean d = dao.addPlan("diet", memberId, trainerId, template.getDietTitle(), template.getDietDetails());
        return w && d;
    }
}
