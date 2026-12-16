package com.skillswap.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import com.skillswap.dao.AvailabilityDAO;
import com.skillswap.exception.DatabaseException;
import com.skillswap.model.MatchingPreference;
import com.skillswap.model.SkillLevel;
import com.skillswap.model.StudentAvailability;
import com.skillswap.util.DBConnectionManager;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Student Availability & Matching Preferences DAO Implementation
 * Author: Priyanshi
 * Description: JDBC operations for weekly availability slots, scheduling conflict queries,
 *              and student matching preferences.
 */
public class AvailabilityDAOImpl implements AvailabilityDAO {

    private final DBConnectionManager dbManager = DBConnectionManager.getInstance();

    @Override
    public int addAvailabilitySlot(StudentAvailability slot) {
        String sql = "INSERT INTO student_availability (student_id, day_of_week, start_time, end_time, preferred_mode, is_active) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, slot.getStudentId());
            stmt.setString(2, slot.getDayOfWeek().toUpperCase());
            stmt.setTime(3, slot.getStartTime());
            stmt.setTime(4, slot.getEndTime());
            stmt.setString(5, slot.getPreferredMode());
            stmt.setBoolean(6, slot.isActive());

            stmt.executeUpdate();
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    slot.setAvailabilityId(id);
                    return id;
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error adding availability slot: " + e.getMessage(), e);
        }
        return 0;
    }

    @Override
    public boolean removeAvailabilitySlot(int availabilityId, int studentId) {
        String sql = "DELETE FROM student_availability WHERE availability_id = ? AND student_id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, availabilityId);
            stmt.setInt(2, studentId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error removing availability slot: " + e.getMessage(), e);
        }
    }

    @Override
    public List<StudentAvailability> findAvailabilityByStudent(int studentId) {
        List<StudentAvailability> list = new ArrayList<>();
        String sql = "SELECT availability_id, student_id, day_of_week, start_time, end_time, preferred_mode, is_active " +
                     "FROM student_availability WHERE student_id = ? AND is_active = TRUE " +
                     "ORDER BY FIELD(day_of_week, 'MONDAY','TUESDAY','WEDNESDAY','THURSDAY','FRIDAY','SATURDAY','SUNDAY'), start_time";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, studentId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new StudentAvailability(
                            rs.getInt("availability_id"),
                            rs.getInt("student_id"),
                            rs.getString("day_of_week"),
                            rs.getTime("start_time"),
                            rs.getTime("end_time"),
                            rs.getString("preferred_mode"),
                            rs.getBoolean("is_active")
                    ));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error loading student availability: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public boolean hasOverlappingSession(int studentId, Timestamp startTime, int durationMinutes) {
        // Overlap exists if existing scheduled session [s, e] intersects [startTime, startTime + durationMinutes]
        String sql = "SELECT 1 FROM study_sessions " +
                     "WHERE (teacher_student_id = ? OR learner_student_id = ?) " +
                     "AND status = 'SCHEDULED' " +
                     "AND scheduled_time < DATE_ADD(?, INTERVAL ? MINUTE) " +
                     "AND DATE_ADD(scheduled_time, INTERVAL duration_minutes MINUTE) > ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, studentId);
            stmt.setInt(2, studentId);
            stmt.setTimestamp(3, startTime);
            stmt.setInt(4, durationMinutes);
            stmt.setTimestamp(5, startTime);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error checking session conflict: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean saveMatchingPreference(MatchingPreference preference) {
        String sql = "INSERT INTO student_preferences (student_id, preferred_mode, prefer_same_department, min_teacher_level) " +
                     "VALUES (?, ?, ?, ?) " +
                     "ON DUPLICATE KEY UPDATE preferred_mode = VALUES(preferred_mode), " +
                     "prefer_same_department = VALUES(prefer_same_department), min_teacher_level = VALUES(min_teacher_level)";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, preference.getStudentId());
            stmt.setString(2, preference.getPreferredMode());
            stmt.setBoolean(3, preference.isPreferSameDepartment());
            stmt.setString(4, preference.getMinTeacherLevel().name());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error saving matching preferences: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<MatchingPreference> findPreferenceByStudent(int studentId) {
        String sql = "SELECT student_id, preferred_mode, prefer_same_department, min_teacher_level " +
                     "FROM student_preferences WHERE student_id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, studentId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new MatchingPreference(
                            rs.getInt("student_id"),
                            rs.getString("preferred_mode"),
                            rs.getBoolean("prefer_same_department"),
                            SkillLevel.fromString(rs.getString("min_teacher_level"))
                    ));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error loading matching preferences: " + e.getMessage(), e);
        }
        return Optional.empty();
    }
}
