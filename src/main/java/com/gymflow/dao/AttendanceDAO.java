package com.gymflow.dao;

import com.gymflow.model.Attendance;
import com.gymflow.util.DBConnection;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Daily attendance (check-ins). One row per member per day - the
 * UNIQUE(member_id, att_date) constraint makes double-marking impossible.
 */
public class AttendanceDAO {

    private Attendance mapRow(ResultSet rs) throws SQLException {
        Attendance a = new Attendance();
        a.setId(rs.getInt("id"));
        a.setMemberId(rs.getInt("member_id"));
        a.setMemberName(rs.getString("member_name"));
        a.setAttDate(rs.getDate("att_date"));
        a.setMarkedBy(rs.getString("marked_by"));
        return a;
    }

    /** Marks a member present for today. Returns false if already marked. */
    public boolean markToday(int memberId, String markedBy) {
        String sql = "INSERT INTO attendance (member_id, att_date, marked_by) VALUES (?, CURDATE(), ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, memberId);
            ps.setString(2, markedBy);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            // Duplicate entry = already marked today
            return false;
        }
    }

    /** Removes today's mark (owner unticked the member). Returns false if there was no mark. */
    public boolean unmarkToday(int memberId) {
        String sql = "DELETE FROM attendance WHERE member_id = ? AND att_date = CURDATE()";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, memberId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /** Member IDs already marked present today - used to render the trainer's checklist. */
    public Set<Integer> getPresentMemberIdsToday() {
        Set<Integer> set = new HashSet<>();
        String sql = "SELECT member_id FROM attendance WHERE att_date = CURDATE()";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                set.add(rs.getInt("member_id"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return set;
    }

    public List<Attendance> getAttendanceForMember(int memberId) {
        List<Attendance> list = new ArrayList<>();
        String sql = "SELECT a.*, u.name AS member_name FROM attendance a JOIN users u ON u.id = a.member_id "
                + "WHERE a.member_id = ? ORDER BY a.att_date DESC LIMIT 60";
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

    /** Owner's attendance overview for one day. */
    public List<Attendance> getAttendanceForDate(Date date) {
        List<Attendance> list = new ArrayList<>();
        String sql = "SELECT a.*, u.name AS member_name FROM attendance a JOIN users u ON u.id = a.member_id "
                + "WHERE a.att_date = ? ORDER BY u.name";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, date);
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
}
