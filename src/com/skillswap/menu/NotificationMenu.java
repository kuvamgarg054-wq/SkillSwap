package com.skillswap.menu;

import java.util.ArrayList;
import java.util.List;
import com.skillswap.model.Notification;
import com.skillswap.model.Student;
import com.skillswap.service.AuthService;
import com.skillswap.service.NotificationService;
import com.skillswap.util.ConsoleFormatter;
import com.skillswap.util.InputReader;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Notification Management Menu UI
 * Author: Kuvam
 * Description: Console UI for reading, filtering, and acknowledging persisted notifications.
 */
public class NotificationMenu {

    private final AuthService authService;
    private final NotificationService notificationService;

    public NotificationMenu(AuthService authService, NotificationService notificationService) {
        this.authService = authService;
        this.notificationService = notificationService;
    }

    public void displayMenu() {
        boolean back = false;
        while (!back) {
            Student current = authService.getCurrentStudent();
            int unread = notificationService.getUnreadCount(current.getUserId());

            ConsoleFormatter.printSectionHeader("NOTIFICATION CENTER (" + unread + " Unread)");
            System.out.println("1. View Unread Notifications");
            System.out.println("2. View All Notifications History");
            System.out.println("3. Mark a Notification as Read");
            System.out.println("4. Mark All Notifications as Read");
            System.out.println("5. Back to Main Dashboard");
            ConsoleFormatter.printDivider();

            int choice = InputReader.readInt("Select option (1-5): ", 1, 5);
            switch (choice) {
                case 1 -> showNotifications(true);
                case 2 -> showNotifications(false);
                case 3 -> markSingleRead();
                case 4 -> markAllRead();
                case 5 -> back = true;
            }
        }
    }

    private void showNotifications(boolean unreadOnly) {
        Student current = authService.getCurrentStudent();
        ConsoleFormatter.printSectionHeader(unreadOnly ? "UNREAD NOTIFICATIONS" : "ALL NOTIFICATIONS");
        List<Notification> list = unreadOnly
                ? notificationService.getUnreadNotifications(current.getUserId())
                : notificationService.getAllNotifications(current.getUserId());

        String[] headers = {"ID", "Type", "Title", "Message", "Status", "Time"};
        List<String[]> rows = new ArrayList<>();
        for (Notification n : list) {
            rows.add(new String[]{
                    String.valueOf(n.getNotificationId()),
                    n.getType().name(),
                    n.getTitle(),
                    n.getMessage(),
                    n.isRead() ? "READ" : "UNREAD",
                    String.valueOf(n.getCreatedAt())
            });
        }
        ConsoleFormatter.printTable(headers, rows);
    }

    private void markSingleRead() {
        Student current = authService.getCurrentStudent();
        showNotifications(true);
        int id = InputReader.readInt("Enter Notification ID to mark as read: ", 1, 100000);
        if (notificationService.markAsRead(id, current.getUserId())) {
            ConsoleFormatter.printSuccess("Notification #" + id + " marked as read.");
        } else {
            ConsoleFormatter.printError("Notification #" + id + " not found for your account.");
        }
    }

    private void markAllRead() {
        Student current = authService.getCurrentStudent();
        int count = notificationService.markAllAsRead(current.getUserId());
        ConsoleFormatter.printSuccess("Marked " + count + " notification(s) as read.");
    }
}
