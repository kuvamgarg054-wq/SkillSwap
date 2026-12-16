package com.skillswap.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import com.skillswap.dao.GroupSessionDAO;
import com.skillswap.exception.DatabaseException;
import com.skillswap.model.AttendanceStatus;
import com.skillswap.model.GroupParticipant;
import com.skillswap.model.GroupSession;
import com.skillswap.model.SessionStatus;
import com.skillswap.util.DBConnectionManager;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Group Learning Sessions DAO Implementation
 * Author: Khushi
 * Description: JDBC operations for group sessions, participant rosters, capacity checks,
 *              and attendance tracking.
 */
public class GroupSessionDAOImpl implements GroupSessionDAO {

    private final DBConnectionManager dbManager = DBConnectionManager.getInstance();

    private static final String BASE_SELECT =
            "SELECT gs.group_session_id, gs.host_student_id, u.full_name AS host_name, " +
            "gs.skill_id, sk.skill_name, gs.title, gs.description, gs.scheduled_time, " +
            "gs.duration_minutes, gs.location_or_link, gs.max_capacity, gs.status, " +
            "(SELECT COUNT(*) FROM group_session_participants gsp " +
            " WHERE gsp.group_session_id = gs.group_session_id AND gsp.attendance_status != 'CANCELLED') AS participant_count " +
            "FROM group_sessions gs " +
            "INNER JOIN users u ON gs.host_student_id = u.user_id " +
            "INNER JOIN skills sk ON gs.skill_id = sk.skill_id ";

    @Override
    public int createGroupSession(GroupSession session) {
        String sql = "INSERT INTO group_sessions (host_student_id, skill_id, title, description, scheduled_time, " +
                     "duration_minutes, location_or_link, max_capacity, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, session.getHostStudentId());
            stmt.setInt(2, session.getSkillId());
            stmt.setString(3, session.getTitle());
            stmt.setString(4, session.getDescription());
            stmt.setTimestamp(5, session.getScheduledTime());
            stmt.setInt(6, session.getDurationMinutes());
            stmt.setString(7, session.getLocationOrLink());
            stmt.setInt(8, session.getMaxCapacity());
            stmt.setString(9, session.getStatus().name());

            stmt.executeUpdate();
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    session.setGroupSessionId(id);
                    return id;
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error creating group session: " + e.getMessage(), e);
        }
        return 0;
    }

    @Override
    public Optional<GroupSession> findById(int groupSessionId) {
        String sql = BASE_SELECT + "WHERE gs.group_session_id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, groupSessionId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error finding group session: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public List<GroupSession> findUpcomingGroupSessions() {
        List<GroupSession> list = new ArrayList<>();
        String sql = BASE_SELECT + "WHERE gs.status = 'SCHEDULED' ORDER BY gs.scheduled_time ASC";
        try (Connection conn = dbManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving upcoming group sessions: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public List<GroupSession> findSessionsForStudent(int studentId) {
        List<GroupSession> list = new ArrayList<>();
        String sql = BASE_SELECT +
                     "WHERE gs.host_student_id = ? OR EXISTS (" +
                     "SELECT 1 FROM group_session_participants p " +
                     "WHERE p.group_session_id = gs.group_session_id AND p.student_id = ? AND p.attendance_status != 'CANCELLED'" +
                     ") ORDER BY gs.scheduled_time DESC";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, studentId);
            stmt.setInt(2, studentId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error loading student group sessions: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public boolean addParticipant(int groupSessionId, int studentId) {
        String sql = "INSERT INTO group_session_participants (group_session_id, student_id, attendance_status) " +
                     "VALUES (?, ?, 'REGISTERED') " +
                     "ON DUPLICATE KEY UPDATE attendance_status = 'REGISTERED'";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, groupSessionId);
            stmt.setInt(2, studentId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error joining group session: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean removeParticipant(int groupSessionId, int studentId) {
        String sql = "UPDATE group_session_participants SET attendance_status = 'CANCELLED' " +
                     "WHERE group_session_id = ? AND student_id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, groupSessionId);
            stmt.setInt(2, studentId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error leaving group session: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean isParticipant(int groupSessionId, int studentId) {
        String sql = "SELECT 1 FROM group_session_participants " +
                     "WHERE group_session_id = ? AND student_id = ? AND attendance_status != 'CANCELLED'";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, groupSessionId);
            stmt.setInt(2, studentId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error checking group participation: " + e.getMessage(), e);
        }
    }

    @Override
    public List<GroupParticipant> findParticipants(int groupSessionId) {
        List<GroupParticipant> list = new ArrayList<>();
        String sql = "SELECT gsp.id, gsp.group_session_id, gsp.student_id, u.full_name, s.roll_number, " +
                     "gsp.attendance_status, gsp.joined_at " +
                     "FROM group_session_participants gsp " +
                     "INNER JOIN users u ON gsp.student_id = u.user_id " +
                     "INNER JOIN students s ON gsp.student_id = s.student_id " +
                     "WHERE gsp.group_session_id = ? AND gsp.attendance_status != 'CANCELLED' " +
                     "ORDER BY gsp.joined_at ASC";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, groupSessionId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new GroupParticipant(
                            rs.getInt("id"),
                            rs.getInt("group_session_id"),
                            rs.getInt("student_id"),
                            rs.getString("full_name"),
                            rs.getString("roll_number"),
                            AttendanceStatus.fromString(rs.getString("attendance_status")),
                            rs.getTimestamp("joined_at")
                    ));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error fetching group participants: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public boolean updateAttendance(int groupSessionId, int studentId, AttendanceStatus status) {
        String sql = "UPDATE group_session_participants SET attendance_status = ? " +
                     "WHERE group_session_id = ? AND student_id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, status.name());
            stmt.setInt(2, groupSessionId);
            stmt.setInt(3, studentId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error updating group attendance: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean updateGroupSessionStatus(int groupSessionId, SessionStatus status) {
        String sql = "UPDATE group_sessions SET status = ? WHERE group_session_id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, status.name());
            stmt.setInt(2, groupSessionId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error updating group session status: " + e.getMessage(), e);
        }
    }

    private GroupSession mapRow(ResultSet rs) throws SQLException {
        return new GroupSession(
                rs.getInt("group_session_id"),
                rs.getInt("host_student_id"),
                rs.getString("host_name"),
                rs.getInt("skill_id"),
                rs.getString("skill_name"),
                rs.getString("title"),
                rs.getString("description"),
                rs.getTimestamp("scheduled_time"),
                rs.getInt("duration_minutes"),
                rs.getString("location_or_link"),
                rs.getInt("max_capacity"),
                rs.getInt("participant_count"),
                SessionStatus.fromString(rs.getString("status"))
        );
    }
}
