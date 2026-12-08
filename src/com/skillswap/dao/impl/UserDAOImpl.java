package com.skillswap.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;
import com.skillswap.dao.UserDAO;
import com.skillswap.exception.DatabaseException;
import com.skillswap.model.Student;
import com.skillswap.model.User;
import com.skillswap.model.UserRole;
import com.skillswap.util.DBConnectionManager;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Registration & Login DAO Implementation
 * Author: Kuvam
 * Description: JDBC implementation for user authentication, registration, and duplicate checks.
 *              Uses try-with-resources, PreparedStatements, and handles SQLExceptions cleanly.
 */
public class UserDAOImpl implements UserDAO {

    private final DBConnectionManager dbManager = DBConnectionManager.getInstance();

    @Override
    public int createUser(User user) {
        String sql = "INSERT INTO users (username, password_hash, full_name, email, phone, role) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getPasswordHash());
            stmt.setString(3, user.getFullName());
            stmt.setString(4, user.getEmail());
            stmt.setString(5, user.getPhone());
            stmt.setString(6, user.getRole() != null ? user.getRole().name() : UserRole.STUDENT.name());

            int affected = stmt.executeUpdate();
            if (affected == 0) {
                throw new DatabaseException("Creating user failed, no rows affected.");
            }

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int generatedId = generatedKeys.getInt(1);
                    user.setUserId(generatedId);
                    return generatedId;
                } else {
                    throw new DatabaseException("Creating user failed, no ID obtained.");
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Database error during user registration: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<User> findByUsername(String username) {
        String sql = "SELECT u.user_id, u.username, u.password_hash, u.full_name, u.email, u.phone, u.role, u.created_at, " +
                     "s.roll_number, s.department, s.semester, s.bio " +
                     "FROM users u LEFT JOIN students s ON u.user_id = s.student_id WHERE u.username = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToUser(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error finding user by username: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public Optional<User> findByEmail(String email) {
        String sql = "SELECT u.user_id, u.username, u.password_hash, u.full_name, u.email, u.phone, u.role, u.created_at, " +
                     "s.roll_number, s.department, s.semester, s.bio " +
                     "FROM users u LEFT JOIN students s ON u.user_id = s.student_id WHERE u.email = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, email);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToUser(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error finding user by email: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public boolean existsByUsername(String username) {
        String sql = "SELECT 1 FROM users WHERE username = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error checking username existence: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean existsByEmail(String email) {
        String sql = "SELECT 1 FROM users WHERE email = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error checking email existence: " + e.getMessage(), e);
        }
    }

    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        int userId = rs.getInt("user_id");
        String username = rs.getString("username");
        String passwordHash = rs.getString("password_hash");
        String fullName = rs.getString("full_name");
        String email = rs.getString("email");
        String phone = rs.getString("phone");
        String rollNumber = rs.getString("roll_number");

        if (rollNumber != null) {
            Student student = new Student(userId, username, passwordHash, fullName, email, phone,
                    rollNumber, rs.getString("department"), rs.getInt("semester"), rs.getString("bio"));
            student.setCreatedAt(rs.getTimestamp("created_at"));
            return student;
        } else {
            // Polymorphic fallback
            Student generic = new Student();
            generic.setUserId(userId);
            generic.setUsername(username);
            generic.setPasswordHash(passwordHash);
            generic.setFullName(fullName);
            generic.setEmail(email);
            generic.setPhone(phone);
            generic.setCreatedAt(rs.getTimestamp("created_at"));
            return generic;
        }
    }
}
