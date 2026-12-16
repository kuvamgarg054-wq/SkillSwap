package com.skillswap.service;

import java.io.File;
import java.io.IOException;
import java.util.List;
import com.skillswap.dao.AdminDAO;
import com.skillswap.dao.impl.AdminDAOImpl;
import com.skillswap.exception.ValidationException;
import com.skillswap.model.AdminActivityLog;
import com.skillswap.model.NotificationType;
import com.skillswap.model.StudentSkill;
import com.skillswap.model.User;
import com.skillswap.model.VerificationStatus;
import com.skillswap.util.DataExporter;
import com.skillswap.util.ValidationUtil;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Admin Management & Skill Verification Service
 * Author: Kuvam
 * Description: Provides administrative controls to manage user accounts (suspend/activate),
 *              review & approve/reject submitted teaching skills, monitor activity logs,
 *              and export audit reports using generics and file handling.
 */
public class AdminService {

    private final AdminDAO adminDAO;
    private final NotificationService notificationService;

    public AdminService() {
        this.adminDAO = new AdminDAOImpl();
        this.notificationService = new NotificationService();
    }

    public AdminService(AdminDAO adminDAO, NotificationService notificationService) {
        this.adminDAO = adminDAO;
        this.notificationService = notificationService;
    }

    /**
     * Retrieves all registered users in the platform.
     */
    public List<User> getAllUsers() {
        return adminDAO.findAllUsers();
    }

    /**
     * Suspends a student account and logs the administrative action.
     */
    public boolean suspendUser(int adminId, int targetUserId, String reason) throws ValidationException {
        if (adminId == targetUserId) {
            throw new ValidationException("An administrator cannot suspend their own account.");
        }
        ValidationUtil.requireNonEmpty(reason, "Suspension reason");
        boolean updated = adminDAO.updateAccountStatus(targetUserId, "SUSPENDED");
        if (updated) {
            adminDAO.logActivity(adminId, "SUSPEND_USER", "Suspended user ID #" + targetUserId + " (" + reason + ")");
            notificationService.sendNotification(targetUserId, NotificationType.SYSTEM,
                    "Account Suspended", "Your account has been suspended: " + reason);
        }
        return updated;
    }

    /**
     * Reactivates a suspended account.
     */
    public boolean activateUser(int adminId, int targetUserId) {
        boolean updated = adminDAO.updateAccountStatus(targetUserId, "ACTIVE");
        if (updated) {
            adminDAO.logActivity(adminId, "ACTIVATE_USER", "Reactivated user ID #" + targetUserId);
            notificationService.sendNotification(targetUserId, NotificationType.SYSTEM,
                    "Account Reactivated", "Your account has been reactivated by the administrator.");
        }
        return updated;
    }

    /**
     * Lists student teaching skills waiting for verification.
     */
    public List<StudentSkill> getPendingSkillVerifications() {
        return adminDAO.findSkillsByVerificationStatus(VerificationStatus.PENDING);
    }

    /**
     * Lists student teaching skills by specific verification status.
     */
    public List<StudentSkill> getSkillsByVerificationStatus(VerificationStatus status) {
        return adminDAO.findSkillsByVerificationStatus(status);
    }

    /**
     * Approves a student's submitted teaching skill and notifies the student.
     */
    public boolean approveSkill(int adminId, int studentSkillId, String notes) throws ValidationException {
        ValidationUtil.requireNonEmpty(notes, "Verification notes");
        boolean ok = adminDAO.updateSkillVerification(studentSkillId, VerificationStatus.VERIFIED, adminId, notes);
        if (ok) {
            int studentId = adminDAO.findStudentIdByStudentSkillId(studentSkillId);
            adminDAO.logActivity(adminId, "VERIFY_SKILL", "Approved student_skill ID #" + studentSkillId + " (" + notes + ")");
            if (studentId > 0) {
                notificationService.sendNotification(studentId, NotificationType.SKILL_VERIFICATION,
                        "Skill Verified!", "Your submitted teaching skill (#" + studentSkillId + ") was approved: " + notes);
            }
        }
        return ok;
    }

    /**
     * Rejects a student's submitted teaching skill and notifies the student.
     */
    public boolean rejectSkill(int adminId, int studentSkillId, String notes) throws ValidationException {
        ValidationUtil.requireNonEmpty(notes, "Rejection reason");
        boolean ok = adminDAO.updateSkillVerification(studentSkillId, VerificationStatus.REJECTED, adminId, notes);
        if (ok) {
            int studentId = adminDAO.findStudentIdByStudentSkillId(studentSkillId);
            adminDAO.logActivity(adminId, "REJECT_SKILL", "Rejected student_skill ID #" + studentSkillId + " (" + notes + ")");
            if (studentId > 0) {
                notificationService.sendNotification(studentId, NotificationType.SKILL_VERIFICATION,
                        "Skill Verification Rejected", "Your submitted skill (#" + studentSkillId + ") was rejected: " + notes);
            }
        }
        return ok;
    }

    /**
     * Fetches recent administrative activity logs.
     */
    public List<AdminActivityLog> getRecentActivityLogs(int limit) {
        return adminDAO.findRecentLogs(limit);
    }

    /**
     * Exports platform activity logs to a text report file using Generic DataExporter.
     */
    public File exportActivityReport(String filePath) throws IOException {
        List<AdminActivityLog> logs = adminDAO.findRecentLogs(100);
        DataExporter<AdminActivityLog> exporter = new DataExporter<>("SkillSwap Admin Activity Audit Report");
        return exporter.exportToFile(filePath, logs, log ->
                String.format("[%s] %s by %s -> %s",
                        log.getCreatedAt(), log.getActionType(), log.getAdminName(), log.getTargetInfo()));
    }
}
