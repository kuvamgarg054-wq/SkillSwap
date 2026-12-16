package com.skillswap.service;

import java.util.List;
import com.skillswap.dao.NotificationDAO;
import com.skillswap.dao.impl.NotificationDAOImpl;
import com.skillswap.model.Notification;
import com.skillswap.model.NotificationType;
import com.skillswap.util.SessionReminderWorker;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Notification Management Service
 * Author: Kuvam
 * Description: Manages persisted student notifications for requests, sessions,
 *              reminders, skill verifications, and group learning activities.
 */
public class NotificationService {

    private final NotificationDAO notificationDAO;

    public NotificationService() {
        this.notificationDAO = new NotificationDAOImpl();
    }

    public NotificationService(NotificationDAO notificationDAO) {
        this.notificationDAO = notificationDAO;
    }

    /**
     * Sends and persists a notification to the target student.
     */
    public Notification sendNotification(int studentId, NotificationType type, String title, String message) {
        Notification notification = new Notification(0, studentId, type, title, message, false, null);
        int id = notificationDAO.createNotification(notification);
        notification.setNotificationId(id);

        // Also notify thread-safe runtime queue for immediate console banner visibility
        SessionReminderWorker.addNotification("[" + title + "] " + message);
        return notification;
    }

    /**
     * Retrieves all notifications for a student.
     */
    public List<Notification> getAllNotifications(int studentId) {
        return notificationDAO.findByStudentId(studentId, false);
    }

    /**
     * Retrieves unread notifications only.
     */
    public List<Notification> getUnreadNotifications(int studentId) {
        return notificationDAO.findByStudentId(studentId, true);
    }

    /**
     * Counts unread notifications.
     */
    public int getUnreadCount(int studentId) {
        return notificationDAO.countUnread(studentId);
    }

    /**
     * Marks a single notification as read.
     */
    public boolean markAsRead(int notificationId, int studentId) {
        return notificationDAO.markAsRead(notificationId, studentId);
    }

    /**
     * Marks all notifications as read for a student.
     */
    public int markAllAsRead(int studentId) {
        return notificationDAO.markAllAsRead(studentId);
    }
}
