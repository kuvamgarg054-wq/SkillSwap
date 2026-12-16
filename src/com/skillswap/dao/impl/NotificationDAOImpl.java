package com.skillswap.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import com.skillswap.dao.NotificationDAO;
import com.skillswap.exception.DatabaseException;
import com.skillswap.model.Notification;
import com.skillswap.model.NotificationType;
import com.skillswap.util.DBConnectionManager;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Notification Management DAO Implementation
 * Author: Kuvam
 * Description: JDBC persistence implementation for user notifications.
 */
public class NotificationDAOImpl implements NotificationDAO {

    private final DBConnectionManager dbManager = DBConnectionManager.getInstance();

    @Override
    public int createNotification(Notification notification) {
        String sql = "INSERT INTO notifications (student_id, notification_type, title, message, is_read) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, notification.getStudentId());
            stmt.setString(2, notification.getType().name());
            stmt.setString(3, notification.getTitle());
            stmt.setString(4, notification.getMessage());
            stmt.setBoolean(5, notification.isRead());

            stmt.executeUpdate();
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    notification.setNotificationId(id);
                    return id;
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error creating notification: " + e.getMessage(), e);
        }
        return 0;
    }

    @Override
    public List<Notification> findByStudentId(int studentId, boolean unreadOnly) {
        List<Notification> list = new ArrayList<>();
        String sql = "SELECT notification_id, student_id, notification_type, title, message, is_read, created_at " +
                     "FROM notifications WHERE student_id = ? " +
                     (unreadOnly ? "AND is_read = FALSE " : "") +
                     "ORDER BY created_at DESC, notification_id DESC";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, studentId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new Notification(
                            rs.getInt("notification_id"),
                            rs.getInt("student_id"),
                            NotificationType.fromString(rs.getString("notification_type")),
                            rs.getString("title"),
                            rs.getString("message"),
                            rs.getBoolean("is_read"),
                            rs.getTimestamp("created_at")
                    ));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving notifications: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public int countUnread(int studentId) {
        String sql = "SELECT COUNT(*) FROM notifications WHERE student_id = ? AND is_read = FALSE";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, studentId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error counting unread notifications: " + e.getMessage(), e);
        }
        return 0;
    }

    @Override
    public boolean markAsRead(int notificationId, int studentId) {
        String sql = "UPDATE notifications SET is_read = TRUE WHERE notification_id = ? AND student_id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, notificationId);
            stmt.setInt(2, studentId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error marking notification read: " + e.getMessage(), e);
        }
    }

    @Override
    public int markAllAsRead(int studentId) {
        String sql = "UPDATE notifications SET is_read = TRUE WHERE student_id = ? AND is_read = FALSE";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, studentId);
            return stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Error marking all notifications read: " + e.getMessage(), e);
        }
    }
}
