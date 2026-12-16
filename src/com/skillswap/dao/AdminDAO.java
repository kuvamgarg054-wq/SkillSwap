package com.skillswap.dao;

import java.util.List;
import com.skillswap.model.AdminActivityLog;
import com.skillswap.model.StudentSkill;
import com.skillswap.model.User;
import com.skillswap.model.VerificationStatus;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Admin Management & Skill Verification DAO
 * Author: Kuvam
 * Description: Data Access Object interface for administrative user management,
 *              skill verification reviews, and platform activity monitoring.
 */
public interface AdminDAO {

    /**
     * Lists all registered users (students and admins).
     */
    List<User> findAllUsers();

    /**
     * Updates a user's account status (ACTIVE or SUSPENDED).
     */
    boolean updateAccountStatus(int userId, String accountStatus);

    /**
     * Fetches student TEACH skills waiting for admin verification (or by status).
     */
    List<StudentSkill> findSkillsByVerificationStatus(VerificationStatus status);

    /**
     * Approves or rejects a student's submitted skill.
     */
    boolean updateSkillVerification(int studentSkillId, VerificationStatus status, int adminId, String notes);

    /**
     * Finds the student owner ID for a student_skills record.
     */
    int findStudentIdByStudentSkillId(int studentSkillId);

    /**
     * Records an admin audit log entry.
     */
    void logActivity(int adminId, String actionType, String targetInfo);

    /**
     * Retrieves recent platform admin activity logs.
     */
    List<AdminActivityLog> findRecentLogs(int limit);
}
