package com.skillswap.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import com.skillswap.dao.StudySessionDAO;
import com.skillswap.exception.DatabaseException;
import com.skillswap.model.SessionStatus;
import com.skillswap.model.StudySession;
import com.skillswap.util.DBConnectionManager;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Session Management DAO Implementation
 * Author: Khushi
 * Description: JDBC operations for scheduling, updating, and fetching study sessions.
 */
public class StudySessionDAOImpl implements StudySessionDAO {

    private final DBConnectionManager dbManager = DBConnectionManager.getInstance();

    @Override
    public int createSession(StudySession session) {
        String sql = "INSERT INTO study_sessions (request_id, teacher_student_id, learner_student_id, skill_id, " +
                     "scheduled_time, duration_minutes, location_or_link, status, notes) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            if (session.getRequestId() != null) {
                stmt.setInt(1, session.getRequestId());
            } else {
                stmt.setNull(1, java.sql.Types.INTEGER);
            }
            stmt.setInt(2, session.getTeacherStudentId());
            stmt.setInt(3, session.getLearnerStudentId());
            stmt.setInt(4, session.getSkillId());
            stmt.setTimestamp(5, session.getScheduledTime());
            stmt.setInt(6, session.getDurationMinutes());
            stmt.setString(7, session.getLocationOrLink());
            stmt.setString(8, session.getStatus() != null ? session.getStatus().name() : SessionStatus.SCHEDULED.name());
            stmt.setString(9, session.getNotes());

            stmt.executeUpdate();
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    session.setSessionId(id);
                    return id;
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error scheduling study session: " + e.getMessage(), e);
        }
        return 0;
    }

    @Override
    public Optional<StudySession> findById(int sessionId) {
        String sql = "SELECT ss.session_id, ss.request_id, ss.teacher_student_id, u1.full_name AS teacher_name, " +
                     "ss.learner_student_id, u2.full_name AS learner_name, " +
                     "ss.skill_id, sk.skill_name, ss.scheduled_time, ss.duration_minutes, " +
                     "ss.location_or_link, ss.status, ss.notes " +
                     "FROM study_sessions ss " +
                     "INNER JOIN users u1 ON ss.teacher_student_id = u1.user_id " +
                     "INNER JOIN users u2 ON ss.learner_student_id = u2.user_id " +
                     "INNER JOIN skills sk ON ss.skill_id = sk.skill_id " +
                     "WHERE ss.session_id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, sessionId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRowToSession(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error finding session by ID: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public boolean updateStatus(int sessionId, SessionStatus newStatus, String notes) {
        String sql = "UPDATE study_sessions SET status = ?, notes = COALESCE(?, notes) WHERE session_id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, newStatus.name());
            stmt.setString(2, notes);
            stmt.setInt(3, sessionId);

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error updating session status: " + e.getMessage(), e);
        }
    }

    @Override
    public List<StudySession> findSessionsByStudentId(int studentId) {
        List<StudySession> list = new ArrayList<>();
        String sql = "SELECT ss.session_id, ss.request_id, ss.teacher_student_id, u1.full_name AS teacher_name, " +
                     "ss.learner_student_id, u2.full_name AS learner_name, " +
                     "ss.skill_id, sk.skill_name, ss.scheduled_time, ss.duration_minutes, " +
                     "ss.location_or_link, ss.status, ss.notes " +
                     "FROM study_sessions ss " +
                     "INNER JOIN users u1 ON ss.teacher_student_id = u1.user_id " +
                     "INNER JOIN users u2 ON ss.learner_student_id = u2.user_id " +
                     "INNER JOIN skills sk ON ss.skill_id = sk.skill_id " +
                     "WHERE ss.teacher_student_id = ? OR ss.learner_student_id = ? " +
                     "ORDER BY ss.scheduled_time DESC";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, studentId);
            stmt.setInt(2, studentId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToSession(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving student sessions: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public List<StudySession> findUpcomingSessions(int studentId) {
        List<StudySession> list = new ArrayList<>();
        String sql = "SELECT ss.session_id, ss.request_id, ss.teacher_student_id, u1.full_name AS teacher_name, " +
                     "ss.learner_student_id, u2.full_name AS learner_name, " +
                     "ss.skill_id, sk.skill_name, ss.scheduled_time, ss.duration_minutes, " +
                     "ss.location_or_link, ss.status, ss.notes " +
                     "FROM study_sessions ss " +
                     "INNER JOIN users u1 ON ss.teacher_student_id = u1.user_id " +
                     "INNER JOIN users u2 ON ss.learner_student_id = u2.user_id " +
                     "INNER JOIN skills sk ON ss.skill_id = sk.skill_id " +
                     "WHERE (ss.teacher_student_id = ? OR ss.learner_student_id = ?) AND ss.status = 'SCHEDULED' " +
                     "ORDER BY ss.scheduled_time ASC";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, studentId);
            stmt.setInt(2, studentId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToSession(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving upcoming sessions: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public List<StudySession> findCompletedSessions(int studentId) {
        List<StudySession> list = new ArrayList<>();
        String sql = "SELECT ss.session_id, ss.request_id, ss.teacher_student_id, u1.full_name AS teacher_name, " +
                     "ss.learner_student_id, u2.full_name AS learner_name, " +
                     "ss.skill_id, sk.skill_name, ss.scheduled_time, ss.duration_minutes, " +
                     "ss.location_or_link, ss.status, ss.notes " +
                     "FROM study_sessions ss " +
                     "INNER JOIN users u1 ON ss.teacher_student_id = u1.user_id " +
                     "INNER JOIN users u2 ON ss.learner_student_id = u2.user_id " +
                     "INNER JOIN skills sk ON ss.skill_id = sk.skill_id " +
                     "WHERE (ss.teacher_student_id = ? OR ss.learner_student_id = ?) AND ss.status = 'COMPLETED' " +
                     "ORDER BY ss.scheduled_time DESC";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, studentId);
            stmt.setInt(2, studentId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToSession(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving completed sessions: " + e.getMessage(), e);
        }
        return list;
    }

    private StudySession mapRowToSession(ResultSet rs) throws SQLException {
        Integer reqId = rs.getInt("request_id");
        if (rs.wasNull()) reqId = null;

        return new StudySession(
                rs.getInt("session_id"),
                reqId,
                rs.getInt("teacher_student_id"),
                rs.getString("teacher_name"),
                rs.getInt("learner_student_id"),
                rs.getString("learner_name"),
                rs.getInt("skill_id"),
                rs.getString("skill_name"),
                rs.getTimestamp("scheduled_time"),
                rs.getInt("duration_minutes"),
                rs.getString("location_or_link"),
                SessionStatus.fromString(rs.getString("status")),
                rs.getString("notes")
        );
    }
}
