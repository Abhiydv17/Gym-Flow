package com.gymflow.dao;

import com.gymflow.model.User;
import com.gymflow.util.DBConnection;
import com.gymflow.util.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * All database operations for the users table (owners, trainers, members).
 */
public class UserDAO {

    private User mapRow(ResultSet rs) throws SQLException {
        User u = new User();
        u.setId(rs.getInt("id"));
        u.setName(rs.getString("name"));
        u.setEmail(rs.getString("email"));
        u.setPhone(rs.getString("phone"));
        u.setRole(rs.getString("role"));
        u.setGoal(rs.getString("goal"));
        return u;
    }

    /** Validates login credentials. Returns the User on success, else null. */
    public User login(String email, String plainPassword) {
        String sql = "SELECT * FROM users WHERE email = ? AND password = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, PasswordUtil.hash(plainPassword));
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

    /** Creates a user with any role. The password is hashed before storing. Returns false on duplicate email. */
    public boolean createUser(User user) {
        String sql = "INSERT INTO users (name, email, password, phone, role, goal) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, user.getName());
            ps.setString(2, user.getEmail());
            ps.setString(3, PasswordUtil.hash(user.getPassword()));
            ps.setString(4, user.getPhone());
            ps.setString(5, user.getRole());
            ps.setString(6, user.getGoal());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            // Most likely a duplicate email (UNIQUE constraint)
            return false;
        }
    }

    /** Public self-registration - always creates a MEMBER account. */
    public boolean register(User user) {
        user.setRole("MEMBER");
        return createUser(user);
    }

    public User getById(int id) {
        String sql = "SELECT * FROM users WHERE id = ?";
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

    /** All users with the given role, e.g. "MEMBER" or "TRAINER". */
    public List<User> listByRole(String role) {
        List<User> list = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE role = ? ORDER BY name";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, role);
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

    public boolean updateUser(User user) {
        String sql = "UPDATE users SET name = ?, email = ?, phone = ?, goal = ? WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, user.getName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPhone());
            ps.setString(4, user.getGoal());
            ps.setInt(5, user.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteUser(int id) {
        String sql = "DELETE FROM users WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Members currently assigned to a trainer - i.e. their latest membership
     * names this trainer and has not expired.
     */
    public List<User> getMembersOfTrainer(int trainerId) {
        List<User> list = new ArrayList<>();
        String sql = "SELECT u.* FROM users u JOIN memberships m ON m.member_id = u.id "
                + "WHERE m.trainer_id = ? AND m.end_date >= CURDATE() "
                + "AND m.id = (SELECT MAX(m2.id) FROM memberships m2 WHERE m2.member_id = u.id) "
                + "ORDER BY u.name";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, trainerId);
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

    /** True if this member's current membership is assigned to this trainer. */
    public boolean isAssignedTo(int memberId, int trainerId) {
        for (User u : getMembersOfTrainer(trainerId)) {
            if (u.getId() == memberId) return true;
        }
        return false;
    }
}
