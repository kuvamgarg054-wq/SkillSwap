package com.skillswap.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import com.skillswap.dao.AdminDAO;
import com.skillswap.exception.DatabaseException;
import com.skillswap.model.Admin;
import com.skillswap.model.AdminActivityLog;
import com.skillswap.model.Skill;
import com.skillswap.model.SkillLevel;
import com.skillswap.model.SkillType;
import com.skillswap.model.Student;
import com.skillswap.model.StudentSkill;
import com.skillswap.model.User;
import com.skillswap.model.UserRole;
import com.skillswap.model.VerificationStatus;
import com.skillswap.util.DBConnectionManager;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Admin Management & Skill Verification DAO Implementation
 * Author: Kuvam
 * Description: JDBC implementation for admin user management, skill verification approvals,
 *              and platform audit logging.
 */
public class AdminDAOImpl implements AdminDAO {

    private final DBConnectionManager dbManager = DBConnectionManager.getInstance();

    @Override
    public List<User> findAllUsers() {
        List<User> list = new ArrayList<>();
        String sql = "SELECT u.user_id, u.username, u.password_hash, u.full_name, u.email, u.phone, " +
                     "u.role, u.account_status, u.created_at, s.roll_number, s.department, s.semester, s.bio " +
                     "FROM users u LEFT JOIN students s ON u.user_id = s.student_id ORDER BY u.user_id ASC";
        try (Connection conn = dbManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                UserRole role = UserRole.fromString(rs.getString("role"));
                User u;
                if (role == UserRole.ADMIN) {
                    u = new Admin(
                            rs.getInt("user_id"),
                            rs.getString("username"),
                            rs.getString("password_hash"),
                            rs.getString("full_name"),
                            rs.getString("email"),
                            rs.getString("phone"),
                            "ADMIN"
                    );
                } else {
                    u = new Student(
                            rs.getInt("user_id"),
                            rs.getString("username"),
                            rs.getString("password_hash"),
                            rs.getString("full_name"),
                            rs.getString("email"),
                            rs.getString("phone"),
                            rs.getString("roll_number") != null ? rs.getString("roll_number") : "N/A",
                            rs.getString("department") != null ? rs.getString("department") : "General",
                            rs.getInt("semester"),
                            rs.getString("bio")
                    );
                }
                u.setAccountStatus(rs.getString("account_status"));
                u.setCreatedAt(rs.getTimestamp("created_at"));
                list.add(u);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error loading all users for admin: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public boolean updateAccountStatus(int userId, String accountStatus) {
        String sql = "UPDATE users SET account_status = ? WHERE user_id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, accountStatus);
            stmt.setInt(2, userId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error updating user account status: " + e.getMessage(), e);
        }
    }

    @Override
    public List<StudentSkill> findSkillsByVerificationStatus(VerificationStatus status) {
        List<StudentSkill> list = new ArrayList<>();
        String sql = "SELECT ss.id, ss.student_id, u.full_name AS student_name, ss.skill_type, ss.skill_level, " +
                     "ss.years_experience, ss.verification_status, sk.skill_id, sk.skill_name, sk.category, sk.description " +
                     "FROM student_skills ss " +
                     "INNER JOIN users u ON ss.student_id = u.user_id " +
                     "INNER JOIN skills sk ON ss.skill_id = sk.skill_id " +
                     "WHERE ss.skill_type = 'TEACH' AND ss.verification_status = ? " +
                     "ORDER BY ss.created_at ASC";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, status.name());
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Skill skill = new Skill(
                            rs.getInt("skill_id"),
                            rs.getString("skill_name"),
                            rs.getString("category"),
                            rs.getString("description")
                    );
                    StudentSkill ss = new StudentSkill(
                            rs.getInt("id"),
                            rs.getInt("student_id"),
                            skill,
                            SkillType.valueOf(rs.getString("skill_type")),
                            SkillLevel.valueOf(rs.getString("skill_level")),
                            rs.getDouble("years_experience")
                    );
                    ss.setVerificationStatus(VerificationStatus.fromString(rs.getString("verification_status")));
                    ss.setStudentName(rs.getString("student_name"));
                    list.add(ss);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving skills for verification: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public boolean updateSkillVerification(int studentSkillId, VerificationStatus status, int adminId, String notes) {
        String sql = "UPDATE student_skills SET verification_status = ?, verified_by = ?, " +
                     "verification_notes = ?, verified_at = CURRENT_TIMESTAMP WHERE id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, status.name());
            stmt.setInt(2, adminId);
            stmt.setString(3, notes);
            stmt.setInt(4, studentSkillId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error updating skill verification status: " + e.getMessage(), e);
        }
    }

    @Override
    public int findStudentIdByStudentSkillId(int studentSkillId) {
        String sql = "SELECT student_id FROM student_skills WHERE id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, studentSkillId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("student_id");
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error looking up student skill owner: " + e.getMessage(), e);
        }
        return -1;
    }

    @Override
    public void logActivity(int adminId, String actionType, String targetInfo) {
        String sql = "INSERT INTO admin_activity_logs (admin_id, action_type, target_info) VALUES (?, ?, ?)";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, adminId);
            stmt.setString(2, actionType);
            stmt.setString(3, targetInfo);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Error logging admin activity: " + e.getMessage(), e);
        }
    }

    @Override
    public List<AdminActivityLog> findRecentLogs(int limit) {
        List<AdminActivityLog> logs = new ArrayList<>();
        String sql = "SELECT al.log_id, al.admin_id, u.full_name AS admin_name, al.action_type, al.target_info, al.created_at " +
                     "FROM admin_activity_logs al INNER JOIN users u ON al.admin_id = u.user_id " +
                     "ORDER BY al.created_at DESC, al.log_id DESC LIMIT ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, limit > 0 ? limit : 25);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    logs.add(new AdminActivityLog(
                            rs.getInt("log_id"),
                            rs.getInt("admin_id"),
                            rs.getString("admin_name"),
                            rs.getString("action_type"),
                            rs.getString("target_info"),
                            rs.getTimestamp("created_at")
                    ));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error fetching admin activity logs: " + e.getMessage(), e);
        }
        return logs;
    }
}
