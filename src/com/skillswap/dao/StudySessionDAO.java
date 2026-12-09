package com.skillswap.dao;

import java.util.List;
import java.util.Optional;
import com.skillswap.model.StudySession;
import com.skillswap.model.SessionStatus;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Session Management DAO Interface
 * Author: Khushi
 * Description: Data Access Object interface for scheduling, updating, and querying study sessions.
 */
public interface StudySessionDAO {

    /**
     * Inserts a newly scheduled study session.
     */
    int createSession(StudySession session);

    /**
     * Finds session by ID.
     */
    Optional<StudySession> findById(int sessionId);

    /**
     * Updates session status (COMPLETED, CANCELLED).
     */
    boolean updateStatus(int sessionId, SessionStatus newStatus, String notes);

    /**
     * Retrieves all sessions where the student is either teacher or learner.
     */
    List<StudySession> findSessionsByStudentId(int studentId);

    /**
     * Retrieves upcoming scheduled sessions for a student.
     */
    List<StudySession> findUpcomingSessions(int studentId);

    /**
     * Retrieves completed sessions for a student.
     */
    List<StudySession> findCompletedSessions(int studentId);
}
