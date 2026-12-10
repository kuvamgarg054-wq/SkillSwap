package com.skillswap.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import com.skillswap.dao.LearningRequestDAO;
import com.skillswap.exception.DatabaseException;
import com.skillswap.model.LearningRequest;
import com.skillswap.model.RequestStatus;
import com.skillswap.util.DBConnectionManager;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Learning Requests DAO Implementation
 * Author: Khushi
 * Description: JDBC operations for creating, updating, and fetching peer learning requests.
 */
public class LearningRequestDAOImpl implements LearningRequestDAO {

    private final DBConnectionManager dbManager = DBConnectionManager.getInstance();

    @Override
    public int createRequest(LearningRequest request) {
        String sql = "INSERT INTO learning_requests (sender_student_id, receiver_student_id, skill_id, message, status) " +
                     "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, request.getSenderStudentId());
            stmt.setInt(2, request.getReceiverStudentId());
            stmt.setInt(3, request.getSkillId());
            stmt.setString(4, request.getMessage());
            stmt.setString(5, request.getStatus() != null ? request.getStatus().name() : RequestStatus.PENDING.name());

            stmt.executeUpdate();
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    request.setRequestId(id);
                    return id;
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error creating learning request: " + e.getMessage(), e);
        }
        return 0;
    }

    @Override
    public Optional<LearningRequest> findById(int requestId) {
        String sql = "SELECT lr.request_id, lr.sender_student_id, u1.full_name AS sender_name, " +
                     "lr.receiver_student_id, u2.full_name AS receiver_name, " +
                     "lr.skill_id, sk.skill_name, lr.message, lr.status, lr.created_at " +
                     "FROM learning_requests lr " +
                     "INNER JOIN users u1 ON lr.sender_student_id = u1.user_id " +
                     "INNER JOIN users u2 ON lr.receiver_student_id = u2.user_id " +
                     "INNER JOIN skills sk ON lr.skill_id = sk.skill_id " +
                     "WHERE lr.request_id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, requestId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRowToRequest(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error finding learning request: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public boolean updateStatus(int requestId, RequestStatus newStatus) {
        String sql = "UPDATE learning_requests SET status = ? WHERE request_id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, newStatus.name());
            stmt.setInt(2, requestId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error updating learning request status: " + e.getMessage(), e);
        }
    }

    @Override
    public List<LearningRequest> findReceivedRequests(int receiverStudentId) {
        List<LearningRequest> list = new ArrayList<>();
        String sql = "SELECT lr.request_id, lr.sender_student_id, u1.full_name AS sender_name, " +
                     "lr.receiver_student_id, u2.full_name AS receiver_name, " +
                     "lr.skill_id, sk.skill_name, lr.message, lr.status, lr.created_at " +
                     "FROM learning_requests lr " +
                     "INNER JOIN users u1 ON lr.sender_student_id = u1.user_id " +
                     "INNER JOIN users u2 ON lr.receiver_student_id = u2.user_id " +
                     "INNER JOIN skills sk ON lr.skill_id = sk.skill_id " +
                     "WHERE lr.receiver_student_id = ? ORDER BY lr.created_at DESC";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, receiverStudentId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToRequest(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error querying inbox requests: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public List<LearningRequest> findSentRequests(int senderStudentId) {
        List<LearningRequest> list = new ArrayList<>();
        String sql = "SELECT lr.request_id, lr.sender_student_id, u1.full_name AS sender_name, " +
                     "lr.receiver_student_id, u2.full_name AS receiver_name, " +
                     "lr.skill_id, sk.skill_name, lr.message, lr.status, lr.created_at " +
                     "FROM learning_requests lr " +
                     "INNER JOIN users u1 ON lr.sender_student_id = u1.user_id " +
                     "INNER JOIN users u2 ON lr.receiver_student_id = u2.user_id " +
                     "INNER JOIN skills sk ON lr.skill_id = sk.skill_id " +
                     "WHERE lr.sender_student_id = ? ORDER BY lr.created_at DESC";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, senderStudentId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToRequest(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error querying outbox requests: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public boolean hasPendingRequest(int senderId, int receiverId, int skillId) {
        String sql = "SELECT 1 FROM learning_requests WHERE sender_student_id = ? AND receiver_student_id = ? AND skill_id = ? AND status = 'PENDING'";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, senderId);
            stmt.setInt(2, receiverId);
            stmt.setInt(3, skillId);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error checking duplicate pending requests: " + e.getMessage(), e);
        }
    }

    private LearningRequest mapRowToRequest(ResultSet rs) throws SQLException {
        return new LearningRequest(
                rs.getInt("request_id"),
                rs.getInt("sender_student_id"),
                rs.getString("sender_name"),
                rs.getInt("receiver_student_id"),
                rs.getString("receiver_name"),
                rs.getInt("skill_id"),
                rs.getString("skill_name"),
                rs.getString("message"),
                RequestStatus.fromString(rs.getString("status")),
                rs.getTimestamp("created_at")
        );
    }
}
