package com.skillswap.dao;

import java.util.List;
import java.util.Optional;
import com.skillswap.model.AttendanceStatus;
import com.skillswap.model.GroupParticipant;
import com.skillswap.model.GroupSession;
import com.skillswap.model.SessionStatus;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Group Learning Sessions DAO
 * Author: Khushi
 * Description: Data Access Object interface for creating group sessions,
 *              managing participants, capacity, and tracking attendance.
 */
public interface GroupSessionDAO {

    /**
     * Creates a new group learning session.
     */
    int createGroupSession(GroupSession session);

    /**
     * Finds a group session by ID including participant count.
     */
    Optional<GroupSession> findById(int groupSessionId);

    /**
     * Retrieves all upcoming scheduled group sessions.
     */
    List<GroupSession> findUpcomingGroupSessions();

    /**
     * Retrieves all group sessions hosted by or joined by a student.
     */
    List<GroupSession> findSessionsForStudent(int studentId);

    /**
     * Registers a student as a participant in a group session.
     */
    boolean addParticipant(int groupSessionId, int studentId);

    /**
     * Removes a participant registration from a group session.
     */
    boolean removeParticipant(int groupSessionId, int studentId);

    /**
     * Checks if a student is already registered in the group session.
     */
    boolean isParticipant(int groupSessionId, int studentId);

    /**
     * Lists all participants and their attendance status for a group session.
     */
    List<GroupParticipant> findParticipants(int groupSessionId);

    /**
     * Updates a participant's attendance status (ATTENDED, ABSENT, etc.).
     */
    boolean updateAttendance(int groupSessionId, int studentId, AttendanceStatus status);

    /**
     * Updates the overall status of a group session (COMPLETED, CANCELLED).
     */
    boolean updateGroupSessionStatus(int groupSessionId, SessionStatus status);
}
