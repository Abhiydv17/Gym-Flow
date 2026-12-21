package com.gymflow.dao;

import com.gymflow.model.Membership;
import com.gymflow.model.Plan;
import com.gymflow.util.DBConnection;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Memberships. Creating or renewing a membership AUTOMATICALLY generates
 * the member's monthly fee schedule in the same database transaction -
 * one PENDING fee row per month of the plan, due on the same day each month.
 */
public class MembershipDAO {

    private Membership mapRow(ResultSet rs) throws SQLException {
        Membership m = new Membership();
        m.setId(rs.getInt("id"));
        m.setMemberId(rs.getInt("member_id"));
        m.setMemberName(rs.getString("member_name"));
        m.setPlanId(rs.getInt("plan_id"));
        m.setPlanName(rs.getString("plan_name"));
        m.setStartDate(rs.getDate("start_date"));
        m.setEndDate(rs.getDate("end_date"));
        int trainerId = rs.getInt("trainer_id");
        m.setTrainerId(rs.wasNull() ? null : trainerId);
        m.setTrainerName(rs.getString("trainer_name"));
        return m;
    }

    private static final String SELECT =
            "SELECT m.*, u.name AS member_name, p.name AS plan_name, t.name AS trainer_name "
            + "FROM memberships m "
            + "JOIN users u ON u.id = m.member_id "
            + "JOIN plans p ON p.id = m.plan_id "
            + "LEFT JOIN users t ON t.id = m.trainer_id ";

    /**
     * Creates a membership starting on startDate and auto-generates its
     * monthly fee schedule. Everything happens in one transaction, so a
     * membership never exists without its fee rows.
     */
    public boolean createMembership(int memberId, int planId, LocalDate startDate, Integer trainerId) {
        Plan plan = new PlanDAO().getPlanById(planId);
        if (plan == null) return false;
        LocalDate endDate = startDate.plusMonths(plan.getDurationMonths()).minusDays(1);

        String insertMembership = "INSERT INTO memberships (member_id, plan_id, start_date, end_date, trainer_id) VALUES (?, ?, ?, ?, ?)";
        String insertFee = "INSERT INTO fee_schedule (membership_id, member_id, due_date, amount, status) VALUES (?, ?, ?, ?, 'PENDING')";

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                int membershipId;
                try (PreparedStatement ps = con.prepareStatement(insertMembership, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, memberId);
                    ps.setInt(2, planId);
                    ps.setDate(3, Date.valueOf(startDate));
                    ps.setDate(4, Date.valueOf(endDate));
                    if (trainerId == null) ps.setNull(5, java.sql.Types.INTEGER); else ps.setInt(5, trainerId);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        keys.next();
                        membershipId = keys.getInt(1);
                    }
                }
                // AUTOMATION: one fee row per month of the plan
                try (PreparedStatement ps = con.prepareStatement(insertFee)) {
                    for (int i = 0; i < plan.getDurationMonths(); i++) {
                        ps.setInt(1, membershipId);
                        ps.setInt(2, memberId);
                        ps.setDate(3, Date.valueOf(startDate.plusMonths(i)));
                        ps.setDouble(4, plan.getMonthlyFee());
                        ps.addBatch();
                    }
                    ps.executeBatch();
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

    /** Renews: starts the day after the current membership ends, or today if it already expired. */
    public boolean renewMembership(int memberId, int planId, Integer trainerId) {
        return renewMembership(memberId, planId, trainerId, false);
    }

    /**
     * Renews. When withoutTrainer is true the new membership deliberately has
     * NO trainer (trainer_id NULL) - the old trainer is not carried over.
     */
    public boolean renewMembership(int memberId, int planId, Integer trainerId, boolean withoutTrainer) {
        Membership current = getLatestMembership(memberId);
        LocalDate start;
        if (current != null && current.getEndDate().toLocalDate().isAfter(LocalDate.now())) {
            start = current.getEndDate().toLocalDate().plusDays(1);
        } else {
            start = LocalDate.now();
        }
        if (withoutTrainer) {
            trainerId = null;
        } else if (trainerId == null && current != null) {
            trainerId = current.getTrainerId(); // keep the same trainer on renewal
        }
        return createMembership(memberId, planId, start, trainerId);
    }

    /** The member's most recent membership (the current one), or null if they never had one. */
    public Membership getLatestMembership(int memberId) {
        String sql = SELECT + "WHERE m.member_id = ? ORDER BY m.end_date DESC, m.id DESC LIMIT 1";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, memberId);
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

    /** Latest membership of every member - the owner's member overview. */
    public List<Membership> getLatestMembershipsForAllMembers() {
        List<Membership> list = new ArrayList<>();
        String sql = SELECT + "WHERE m.id = (SELECT m2.id FROM memberships m2 WHERE m2.member_id = m.member_id "
                + "ORDER BY m2.end_date DESC, m2.id DESC LIMIT 1) ORDER BY u.name";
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

    /** AUTOMATION (alerts): current memberships ending within the next given days. */
    public List<Membership> getExpiringWithin(int days) {
        List<Membership> list = new ArrayList<>();
        String sql = SELECT + "WHERE m.end_date BETWEEN CURDATE() AND CURDATE() + INTERVAL ? DAY "
                + "AND m.id = (SELECT m2.id FROM memberships m2 WHERE m2.member_id = m.member_id "
                + "ORDER BY m2.end_date DESC, m2.id DESC LIMIT 1) ORDER BY m.end_date";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, days);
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

    /** Assigns (or changes) the trainer on the member's current membership. */
    public boolean assignTrainer(int memberId, int trainerId) {
        Membership current = getLatestMembership(memberId);
        if (current == null) return false;
        String sql = "UPDATE memberships SET trainer_id = ? WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, trainerId);
            ps.setInt(2, current.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
