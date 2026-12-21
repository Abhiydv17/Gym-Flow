package com.gymflow.dao;

import com.gymflow.model.FeeSchedule;
import com.gymflow.model.Payment;
import com.gymflow.util.DBConnection;
import com.gymflow.util.SchemaMigrator;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Fee schedule and payments. Recording a payment flips the fee row to PAID
 * (with today's date) and writes a payments row, in one transaction.
 */
public class FeeDAO {

    private FeeSchedule mapFee(ResultSet rs) throws SQLException {
        FeeSchedule f = new FeeSchedule();
        f.setId(rs.getInt("id"));
        f.setMembershipId(rs.getInt("membership_id"));
        f.setMemberId(rs.getInt("member_id"));
        f.setMemberName(rs.getString("member_name"));
        f.setMemberPhone(rs.getString("member_phone"));
        f.setDueDate(rs.getDate("due_date"));
        f.setAmount(rs.getDouble("amount"));
        f.setStatus(rs.getString("status"));
        f.setPaidDate(rs.getDate("paid_date"));
        return f;
    }

    private static final String FEE_SELECT =
            "SELECT f.*, u.name AS member_name, u.phone AS member_phone "
            + "FROM fee_schedule f JOIN users u ON u.id = f.member_id ";

    public List<FeeSchedule> getFeesForMember(int memberId) {
        List<FeeSchedule> list = new ArrayList<>();
        String sql = FEE_SELECT + "WHERE f.member_id = ? ORDER BY f.due_date";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, memberId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapFee(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /** All fees, verification-pending first, then unpaid, then paid - the owner's fee desk. */
    public List<FeeSchedule> getAllFees() {
        List<FeeSchedule> list = new ArrayList<>();
        String sql = FEE_SELECT + "ORDER BY CASE f.status WHEN 'VERIFY_PENDING' THEN 0 "
                + "WHEN 'PENDING' THEN 1 ELSE 2 END, f.due_date";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapFee(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /** AUTOMATION (alerts): unpaid fees whose due date has already passed. */
    public List<FeeSchedule> getOverdueFees() {
        List<FeeSchedule> list = new ArrayList<>();
        String sql = FEE_SELECT + "WHERE f.status = 'PENDING' AND f.due_date < CURDATE() ORDER BY f.due_date";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapFee(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /** AUTOMATION (alerts): unpaid fees due today or within the next given days. */
    public List<FeeSchedule> getFeesDueWithin(int days) {
        List<FeeSchedule> list = new ArrayList<>();
        String sql = FEE_SELECT + "WHERE f.status = 'PENDING' AND f.due_date BETWEEN CURDATE() AND CURDATE() + INTERVAL ? DAY ORDER BY f.due_date";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, days);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapFee(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public FeeSchedule getFeeById(int id) {
        String sql = FEE_SELECT + "WHERE f.id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapFee(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /** Records a payment: fee -> PAID today, plus a payments row. One transaction. */
    public boolean recordPayment(int feeId, String method, String recordedBy) {
        FeeSchedule fee = getFeeById(feeId);
        if (fee == null || !"PENDING".equals(fee.getStatus())) return false;

        String updateFee = "UPDATE fee_schedule SET status = 'PAID', paid_date = CURDATE() WHERE id = ?";
        String insertPayment = "INSERT INTO payments (fee_id, member_id, amount, payment_date, method, recorded_by) VALUES (?, ?, ?, CURDATE(), ?, ?)";
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                try (PreparedStatement ps = con.prepareStatement(updateFee)) {
                    ps.setInt(1, feeId);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = con.prepareStatement(insertPayment)) {
                    ps.setInt(1, feeId);
                    ps.setInt(2, fee.getMemberId());
                    ps.setDouble(3, fee.getAmount());
                    ps.setString(4, method);
                    ps.setString(5, recordedBy);
                    ps.executeUpdate();
                }
                con.commit();
                return true;
            } catch (SQLException e) {
                con.rollback();
                e.printStackTrace();
                return false;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Member claims they paid this fee via UPI from their dashboard.
     * SECURITY: this never marks the fee PAID - it only moves it to
     * VERIFY_PENDING until the owner checks their UPI account and approves.
     * Only the fee's own member can claim, and only while it is PENDING.
     */
    public boolean claimUpiPayment(int feeId, int memberId) {
        SchemaMigrator.ensure();
        String sql = "UPDATE fee_schedule SET status = 'VERIFY_PENDING' "
                + "WHERE id = ? AND member_id = ? AND status = 'PENDING'";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, feeId);
            ps.setInt(2, memberId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /** UPI payments members have claimed, waiting for the owner to verify. */
    public List<FeeSchedule> getPendingVerifications() {
        SchemaMigrator.ensure();
        List<FeeSchedule> list = new ArrayList<>();
        String sql = FEE_SELECT + "WHERE f.status = 'VERIFY_PENDING' ORDER BY f.due_date";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapFee(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Owner verified the UPI payment arrived: fee -> PAID today, plus a
     * payments row (method UPI). One transaction. Only VERIFY_PENDING fees.
     */
    public boolean approveUpiPayment(int feeId, String verifiedBy) {
        SchemaMigrator.ensure();
        FeeSchedule fee = getFeeById(feeId);
        if (fee == null || !"VERIFY_PENDING".equals(fee.getStatus())) return false;

        String updateFee = "UPDATE fee_schedule SET status = 'PAID', paid_date = CURDATE() "
                + "WHERE id = ? AND status = 'VERIFY_PENDING'";
        String insertPayment = "INSERT INTO payments (fee_id, member_id, amount, payment_date, method, recorded_by) "
                + "VALUES (?, ?, ?, CURDATE(), 'UPI', ?)";
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                int updated;
                try (PreparedStatement ps = con.prepareStatement(updateFee)) {
                    ps.setInt(1, feeId);
                    updated = ps.executeUpdate();
                }
                if (updated == 0) {
                    con.rollback();
                    return false;
                }
                try (PreparedStatement ps = con.prepareStatement(insertPayment)) {
                    ps.setInt(1, feeId);
                    ps.setInt(2, fee.getMemberId());
                    ps.setDouble(3, fee.getAmount());
                    ps.setString(4, fee.getMemberName() + " via UPI (verified by " + verifiedBy + ")");
                    ps.executeUpdate();
                }
                con.commit();
                return true;
            } catch (SQLException e) {
                con.rollback();
                e.printStackTrace();
                return false;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /** Owner could not find the UPI payment: fee goes back to PENDING. */
    public boolean rejectUpiPayment(int feeId) {
        SchemaMigrator.ensure();
        String sql = "UPDATE fee_schedule SET status = 'PENDING' "
                + "WHERE id = ? AND status = 'VERIFY_PENDING'";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, feeId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Payment> getPaymentsForMember(int memberId) {
        List<Payment> list = new ArrayList<>();
        String sql = "SELECT p.*, u.name AS member_name FROM payments p JOIN users u ON u.id = p.member_id "
                + "WHERE p.member_id = ? ORDER BY p.payment_date DESC, p.id DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, memberId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapPayment(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Payment> getAllPayments() {
        List<Payment> list = new ArrayList<>();
        String sql = "SELECT p.*, u.name AS member_name FROM payments p JOIN users u ON u.id = p.member_id "
                + "ORDER BY p.payment_date DESC, p.id DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapPayment(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    private Payment mapPayment(ResultSet rs) throws SQLException {
        Payment p = new Payment();
        p.setId(rs.getInt("id"));
        p.setFeeId(rs.getInt("fee_id"));
        p.setMemberId(rs.getInt("member_id"));
        p.setMemberName(rs.getString("member_name"));
        p.setAmount(rs.getDouble("amount"));
        p.setPaymentDate(rs.getDate("payment_date"));
        p.setMethod(rs.getString("method"));
        p.setRecordedBy(rs.getString("recorded_by"));
        return p;
    }
}
