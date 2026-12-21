package com.gymflow.dao;

import com.gymflow.model.GymSettings;
import com.gymflow.util.DBConnection;
import com.gymflow.util.SchemaMigrator;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Owner-controlled gym settings: payee name + UPI ID for fee payments. */
public class SettingsDAO {

    public GymSettings getSettings() {
        SchemaMigrator.ensure();
        String sql = "SELECT gym_name, upi_id FROM settings WHERE id = 1";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return new GymSettings(rs.getString("gym_name"), rs.getString("upi_id"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        // Demo defaults so the pay page always renders something sensible.
        return new GymSettings("GymFlow (Demo)", "gymflow@upi");
    }

    public boolean saveSettings(String gymName, String upiId) {
        SchemaMigrator.ensure();
        String sql = "INSERT INTO settings (id, gym_name, upi_id) VALUES (1, ?, ?) "
                + "ON DUPLICATE KEY UPDATE gym_name = VALUES(gym_name), upi_id = VALUES(upi_id)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, gymName);
            ps.setString(2, upiId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
