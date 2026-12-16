package com.skillswap.dao;

import java.util.List;
import com.skillswap.model.Notification;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Notification Management DAO
 * Author: Kuvam
 * Description: Data Access Object interface for storing, retrieving, and marking user notifications.
 */
public interface NotificationDAO {

    /**
     * Persists a new notification record.
     */
    int createNotification(Notification notification);

    /**
     * Retrieves notifications for a student (optionally unread only).
     */
    List<Notification> findByStudentId(int studentId, boolean unreadOnly);

    /**
     * Counts unread notifications for a student.
     */
    int countUnread(int studentId);

    /**
     * Marks a specific notification as read.
     */
    boolean markAsRead(int notificationId, int studentId);

    /**
     * Marks all notifications for a student as read.
     */
    int markAllAsRead(int studentId);
}
