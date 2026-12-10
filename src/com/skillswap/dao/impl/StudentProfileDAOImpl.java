package com.skillswap.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import com.skillswap.dao.StudentProfileDAO;
import com.skillswap.exception.DatabaseException;
import com.skillswap.model.Student;
import com.skillswap.util.DBConnectionManager;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Student Profile Management DAO Implementation
 * Author: Kuvam
 * Description: JDBC operations for reading, updating, and querying student academic profiles.
 */
public class StudentProfileDAOImpl implements StudentProfileDAO {

    private final DBConnectionManager dbManager = DBConnectionManager.getInstance();

    @Override
    public boolean createStudentProfile(Student student) {
        String sql = "INSERT INTO students (student_id, roll_number, department, semester, bio) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, student.getUserId());
            stmt.setString(2, student.getRollNumber());
            stmt.setString(3, student.getDepartment());
            stmt.setInt(4, student.getSemester());
            stmt.setString(5, student.getBio());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error creating student profile: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Student> findById(int studentId) {
        String sql = "SELECT u.user_id, u.username, u.password_hash, u.full_name, u.email, u.phone, u.created_at, " +
                     "s.roll_number, s.department, s.semester, s.bio " +
                     "FROM users u INNER JOIN students s ON u.user_id = s.student_id WHERE s.student_id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, studentId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRowToStudent(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error finding student profile by ID: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public Optional<Student> findByRollNumber(String rollNumber) {
        String sql = "SELECT u.user_id, u.username, u.password_hash, u.full_name, u.email, u.phone, u.created_at, " +
                     "s.roll_number, s.department, s.semester, s.bio " +
                     "FROM users u INNER JOIN students s ON u.user_id = s.student_id WHERE s.roll_number = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, rollNumber);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRowToStudent(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error finding student profile by roll number: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public boolean updateProfile(Student student) {
        String updateUsersSql = "UPDATE users SET full_name = ?, phone = ? WHERE user_id = ?";
        String updateStudentsSql = "UPDATE students SET department = ?, semester = ?, bio = ? WHERE student_id = ?";

        try (Connection conn = dbManager.getConnection()) {
            conn.setAutoCommit(false); // Transaction management
            try (PreparedStatement uStmt = conn.prepareStatement(updateUsersSql);
                 PreparedStatement sStmt = conn.prepareStatement(updateStudentsSql)) {

                uStmt.setString(1, student.getFullName());
                uStmt.setString(2, student.getPhone());
                uStmt.setInt(3, student.getUserId());
                uStmt.executeUpdate();

                sStmt.setString(1, student.getDepartment());
                sStmt.setInt(2, student.getSemester());
                sStmt.setString(3, student.getBio());
                sStmt.setInt(4, student.getUserId());
                sStmt.executeUpdate();

                conn.commit();
                return true;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error updating student profile: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean existsByRollNumber(String rollNumber) {
        String sql = "SELECT 1 FROM students WHERE roll_number = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, rollNumber);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error checking roll number: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Student> findAllStudents() {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT u.user_id, u.username, u.password_hash, u.full_name, u.email, u.phone, u.created_at, " +
                     "s.roll_number, s.department, s.semester, s.bio " +
                     "FROM users u INNER JOIN students s ON u.user_id = s.student_id ORDER BY s.student_id ASC";
        try (Connection conn = dbManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                students.add(mapRowToStudent(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error fetching all student profiles: " + e.getMessage(), e);
        }
        return students;
    }

    private Student mapRowToStudent(ResultSet rs) throws SQLException {
        Student s = new Student(
                rs.getInt("user_id"),
                rs.getString("username"),
                rs.getString("password_hash"),
                rs.getString("full_name"),
                rs.getString("email"),
                rs.getString("phone"),
                rs.getString("roll_number"),
                rs.getString("department"),
                rs.getInt("semester"),
                rs.getString("bio")
        );
        s.setCreatedAt(rs.getTimestamp("created_at"));
        return s;
    }
}
