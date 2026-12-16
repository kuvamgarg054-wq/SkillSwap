package com.skillswap.menu;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import com.skillswap.exception.ValidationException;
import com.skillswap.model.Admin;
import com.skillswap.model.AdminActivityLog;
import com.skillswap.model.StudentSkill;
import com.skillswap.model.User;
import com.skillswap.model.VerificationStatus;
import com.skillswap.service.AdminService;
import com.skillswap.service.AuthService;
import com.skillswap.util.ConsoleFormatter;
import com.skillswap.util.InputReader;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Admin Management & Skill Verification Menu UI
 * Author: Kuvam
 * Description: Console dashboard for administrators to manage user statuses,
 *              review and verify student teaching skills, monitor activity logs,
 *              and export audit reports.
 */
public class AdminMenu {

    private final AuthService authService;
    private final AdminService adminService;

    public AdminMenu(AuthService authService, AdminService adminService) {
        this.authService = authService;
        this.adminService = adminService;
    }

    public void displayMenu() {
        boolean logout = false;
        while (!logout && authService.isAdminLoggedIn()) {
            Admin admin = authService.getCurrentAdmin();
            ConsoleFormatter.printBanner("ADMINISTRATION PORTAL - " + admin.getFullName().toUpperCase());
            System.out.println("1. View All Registered Users");
            System.out.println("2. Suspend a User Account");
            System.out.println("3. Reactivate a Suspended User Account");
            System.out.println("4. Review Pending Skill Verification Requests");
            System.out.println("5. Approve a Submitted Teaching Skill");
            System.out.println("6. Reject a Submitted Teaching Skill");
            System.out.println("7. View Verified Teaching Skills");
            System.out.println("8. Monitor Platform Admin Activity Logs");
            System.out.println("9. Export Admin Audit Report to File");
            System.out.println("10. Logout Admin Session");
            ConsoleFormatter.printDivider();

            int choice = InputReader.readInt("Select Admin Option (1-10): ", 1, 10);
            switch (choice) {
                case 1 -> listAllUsers();
                case 2 -> suspendUser(admin.getUserId());
                case 3 -> activateUser(admin.getUserId());
                case 4 -> viewSkillsByStatus(VerificationStatus.PENDING);
                case 5 -> approveSkill(admin.getUserId());
                case 6 -> rejectSkill(admin.getUserId());
                case 7 -> viewSkillsByStatus(VerificationStatus.VERIFIED);
                case 8 -> viewActivityLogs();
                case 9 -> exportReport();
                case 10 -> {
                    authService.logout();
                    ConsoleFormatter.printSuccess("Admin logged out successfully.");
                    logout = true;
                }
            }
        }
    }

    private void listAllUsers() {
        ConsoleFormatter.printSectionHeader("ALL PLATFORM USERS");
        List<User> users = adminService.getAllUsers();
        String[] headers = {"ID", "Username", "Full Name", "Role", "Status", "Email"};
        List<String[]> rows = new ArrayList<>();
        for (User u : users) {
            rows.add(new String[]{
                    String.valueOf(u.getUserId()),
                    u.getUsername(),
                    u.getFullName(),
                    u.getRole().name(),
                    u.getAccountStatus(),
                    u.getEmail()
            });
        }
        ConsoleFormatter.printTable(headers, rows);
    }

    private void suspendUser(int adminId) {
        listAllUsers();
        int targetId = InputReader.readInt("Enter User ID to SUSPEND: ", 1, 100000);
        String reason = InputReader.readString("Enter suspension reason: ");
        try {
            if (adminService.suspendUser(adminId, targetId, reason)) {
                ConsoleFormatter.printSuccess("User #" + targetId + " has been SUSPENDED.");
            } else {
                ConsoleFormatter.printError("User #" + targetId + " not found.");
            }
        } catch (ValidationException e) {
            ConsoleFormatter.printError(e.getMessage());
        }
    }

    private void activateUser(int adminId) {
        listAllUsers();
        int targetId = InputReader.readInt("Enter User ID to REACTIVATE: ", 1, 100000);
        if (adminService.activateUser(adminId, targetId)) {
            ConsoleFormatter.printSuccess("User #" + targetId + " is now ACTIVE.");
        } else {
            ConsoleFormatter.printError("User #" + targetId + " not found.");
        }
    }

    private void viewSkillsByStatus(VerificationStatus status) {
        ConsoleFormatter.printSectionHeader("TEACHING SKILLS (" + status + ")");
        List<StudentSkill> list = adminService.getSkillsByVerificationStatus(status);
        String[] headers = {"SkillRec ID", "Student Name", "Skill", "Level", "Exp (Yrs)", "Status"};
        List<String[]> rows = new ArrayList<>();
        for (StudentSkill ss : list) {
            rows.add(new String[]{
                    String.valueOf(ss.getId()),
                    ss.getStudentName() != null ? ss.getStudentName() : "Student #" + ss.getStudentId(),
                    ss.getSkill().getSkillName(),
                    ss.getSkillLevel().name(),
                    String.format("%.1f", ss.getYearsExperience()),
                    ss.getVerificationStatus().name()
            });
        }
        ConsoleFormatter.printTable(headers, rows);
    }

    private void approveSkill(int adminId) {
        viewSkillsByStatus(VerificationStatus.PENDING);
        int id = InputReader.readInt("Enter Student-Skill Record ID (SkillRec ID) to APPROVE: ", 1, 100000);
        String notes = InputReader.readOptionalString("Verification Notes", "Verified academic/project competency");
        try {
            if (adminService.approveSkill(adminId, id, notes)) {
                ConsoleFormatter.printSuccess("Skill record #" + id + " VERIFIED and student notified!");
            } else {
                ConsoleFormatter.printError("Skill record #" + id + " not found.");
            }
        } catch (ValidationException e) {
            ConsoleFormatter.printError(e.getMessage());
        }
    }

    private void rejectSkill(int adminId) {
        viewSkillsByStatus(VerificationStatus.PENDING);
        int id = InputReader.readInt("Enter Student-Skill Record ID (SkillRec ID) to REJECT: ", 1, 100000);
        String notes = InputReader.readString("Enter reason for rejection: ");
        try {
            if (adminService.rejectSkill(adminId, id, notes)) {
                ConsoleFormatter.printSuccess("Skill record #" + id + " marked REJECTED and student notified.");
            } else {
                ConsoleFormatter.printError("Skill record #" + id + " not found.");
            }
        } catch (ValidationException e) {
            ConsoleFormatter.printError(e.getMessage());
        }
    }

    private void viewActivityLogs() {
        ConsoleFormatter.printSectionHeader("RECENT ADMIN ACTIVITY AUDIT LOGS");
        List<AdminActivityLog> logs = adminService.getRecentActivityLogs(25);
        String[] headers = {"Log ID", "Admin", "Action", "Details", "Timestamp"};
        List<String[]> rows = new ArrayList<>();
        for (AdminActivityLog log : logs) {
            rows.add(new String[]{
                    String.valueOf(log.getLogId()),
                    log.getAdminName(),
                    log.getActionType(),
                    log.getTargetInfo(),
                    String.valueOf(log.getCreatedAt())
            });
        }
        ConsoleFormatter.printTable(headers, rows);
    }

    private void exportReport() {
        String path = "reports/admin_audit_report.txt";
        try {
            File file = adminService.exportActivityReport(path);
            ConsoleFormatter.printSuccess("Audit report exported to: " + file.getPath());
        } catch (IOException e) {
            ConsoleFormatter.printError("Failed to export report: " + e.getMessage());
        }
    }
}
