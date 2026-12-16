package com.skillswap.model;

import java.sql.Timestamp;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Notification Management
 * Author: Kuvam
 * Description: Entity representing a persisted alert/notification for a student or user.
 */
public class Notification {

    private int notificationId;
    private int studentId;
    private NotificationType type;
    private String title;
    private String message;
    private boolean read;
    private Timestamp createdAt;

    public Notification() {
        this.type = NotificationType.SYSTEM;
        this.read = false;
    }

    public Notification(int notificationId, int studentId, NotificationType type,
                        String title, String message, boolean read, Timestamp createdAt) {
        this.notificationId = notificationId;
        this.studentId = studentId;
        this.type = type != null ? type : NotificationType.SYSTEM;
        this.title = title;
        this.message = message;
        this.read = read;
        this.createdAt = createdAt;
    }

    public int getNotificationId() {
        return notificationId;
    }

    public void setNotificationId(int notificationId) {
        this.notificationId = notificationId;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public NotificationType getType() {
        return type;
    }

    public void setType(NotificationType type) {
        this.type = type;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public boolean isRead() {
        return read;
    }

    public void setRead(boolean read) {
        this.read = read;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s - %s (%s)", type, title, message, read ? "READ" : "UNREAD");
    }
}
