package com.gymflow.dao;

import com.gymflow.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * AUTOMATION: every number on the owner's dashboard is computed live
 * from the data (dates and statuses are never stored by hand).
 */
public class StatsDAO {

    private int countQuery(String sql) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    private double sumQuery(String sql) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public int totalMembers() {
        return countQuery("SELECT COUNT(*) FROM users WHERE role = 'MEMBER'");
    }

    public int totalTrainers() {
        return countQuery("SELECT COUNT(*) FROM users WHERE role = 'TRAINER'");
    }

    /** Memberships whose end date is today or later. */
    public int activeMemberships() {
        return countQuery("SELECT COUNT(DISTINCT member_id) FROM memberships WHERE end_date >= CURDATE()");
    }

    /** Check-ins recorded today. */
    public int todayAttendance() {
        return countQuery("SELECT COUNT(*) FROM attendance WHERE att_date = CURDATE()");
    }

    /** Members with no check-in recorded today. */
    public int todayAbsent() {
        return countQuery("SELECT COUNT(*) FROM users u WHERE u.role = 'MEMBER' "
                + "AND NOT EXISTS (SELECT 1 FROM attendance a "
                + "WHERE a.member_id = u.id AND a.att_date = CURDATE())");
    }

    /** Money collected today. */
    public double todayCollections() {
        return sumQuery("SELECT COALESCE(SUM(amount), 0) FROM payments WHERE payment_date = CURDATE()");
    }

    /** Money collected in the current calendar month. */
    public double monthCollections() {
        return sumQuery("SELECT COALESCE(SUM(amount), 0) FROM payments WHERE YEAR(payment_date) = YEAR(CURDATE()) AND MONTH(payment_date) = MONTH(CURDATE())");
    }

    /** Unpaid fees whose due date has passed. */
    public int overdueFeesCount() {
        return countQuery("SELECT COUNT(*) FROM fee_schedule WHERE status = 'PENDING' AND due_date < CURDATE()");
    }
}
