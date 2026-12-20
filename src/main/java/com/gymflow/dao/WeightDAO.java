package com.gymflow.dao;

import com.gymflow.model.WeightLog;
import com.gymflow.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Members' weight-progress logs.
 */
public class WeightDAO {

    public boolean addLog(int memberId, double weightKg) {
        String sql = "INSERT INTO weight_logs (member_id, weight_kg, log_date) VALUES (?, ?, CURDATE())";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, memberId);
            ps.setDouble(2, weightKg);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<WeightLog> getLogsForMember(int memberId) {
        List<WeightLog> list = new ArrayList<>();
        String sql = "SELECT w.*, u.name AS member_name FROM weight_logs w JOIN users u ON u.id = w.member_id "
                + "WHERE w.member_id = ? ORDER BY w.log_date DESC, w.id DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, memberId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    WeightLog w = new WeightLog();
                    w.setId(rs.getInt("id"));
                    w.setMemberId(rs.getInt("member_id"));
                    w.setMemberName(rs.getString("member_name"));
                    w.setWeightKg(rs.getDouble("weight_kg"));
                    w.setLogDate(rs.getDate("log_date"));
                    list.add(w);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}
