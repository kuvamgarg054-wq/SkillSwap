package com.skillswap.service;

import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;
import com.skillswap.dao.GroupSessionDAO;
import com.skillswap.dao.SkillDAO;
import com.skillswap.dao.impl.GroupSessionDAOImpl;
import com.skillswap.dao.impl.SkillDAOImpl;
import com.skillswap.exception.AvailabilityConflictException;
import com.skillswap.exception.SessionSchedulingException;
import com.skillswap.exception.ValidationException;
import com.skillswap.model.AttendanceStatus;
import com.skillswap.model.GroupParticipant;
import com.skillswap.model.GroupSession;
import com.skillswap.model.NotificationType;
import com.skillswap.model.SessionStatus;
import com.skillswap.model.Skill;
import com.skillswap.util.ValidationUtil;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Group Learning Sessions Service
 * Author: Khushi
 * Description: Manages multi-student group learning workshops, participant registration,
 *              capacity limits, attendance tracking, and completion credit rewards.
 */
public class GroupSessionService {

    private final GroupSessionDAO groupDAO;
    private final SkillDAO skillDAO;
    private final AvailabilityService availabilityService;
    private final NotificationService notificationService;
    private final TimeBankService timeBankService;

    public GroupSessionService() {
        this.groupDAO = new GroupSessionDAOImpl();
        this.skillDAO = new SkillDAOImpl();
        this.availabilityService = new AvailabilityService();
        this.notificationService = new NotificationService();
        this.timeBankService = new TimeBankService();
    }

    /**
     * Hosts and schedules a new group learning session.
     */
    public GroupSession createGroupSession(int hostStudentId, int skillId, String title,
                                           String description, Timestamp scheduledTime,
                                           int durationMinutes, String locationOrLink, int maxCapacity)
            throws SessionSchedulingException, ValidationException {

        ValidationUtil.requireNonEmpty(title, "Group Session Title");
        ValidationUtil.requireNonEmpty(locationOrLink, "Location or Link");
        if (durationMinutes < 15 || durationMinutes > 240) {
            throw new ValidationException("Duration must be between 15 and 240 minutes.");
        }
        if (maxCapacity < 2 || maxCapacity > 100) {
            throw new ValidationException("Group session capacity must be between 2 and 100 participants.");
        }

        Optional<Skill> skillOpt = skillDAO.findSkillById(skillId);
        if (skillOpt.isEmpty()) {
            throw new SessionSchedulingException("Skill ID " + skillId + " does not exist.");
        }

        try {
            availabilityService.checkSessionConflict(hostStudentId, scheduledTime, durationMinutes);
        } catch (AvailabilityConflictException e) {
            throw new SessionSchedulingException(e.getMessage());
        }

        GroupSession session = new GroupSession();
        session.setHostStudentId(hostStudentId);
        session.setSkillId(skillId);
        session.setSkillName(skillOpt.get().getSkillName());
        session.setTitle(title.trim());
        session.setDescription(description != null ? description.trim() : "");
        session.setScheduledTime(scheduledTime);
        session.setDurationMinutes(durationMinutes);
        session.setLocationOrLink(locationOrLink.trim());
        session.setMaxCapacity(maxCapacity);
        session.setStatus(SessionStatus.SCHEDULED);

        int id = groupDAO.createGroupSession(session);
        session.setGroupSessionId(id);
        return session;
    }

    /**
     * Lists all upcoming scheduled group sessions.
     */
    public List<GroupSession> getUpcomingGroupSessions() {
        return groupDAO.findUpcomingGroupSessions();
    }

    /**
     * Lists all group sessions hosted or joined by a student.
     */
    public List<GroupSession> getMyGroupSessions(int studentId) {
        return groupDAO.findSessionsForStudent(studentId);
    }

    /**
     * Registers a student in a group session after checking capacity and duplicate rules.
     */
    public boolean joinGroupSession(int groupSessionId, int studentId) throws SessionSchedulingException {
        GroupSession session = groupDAO.findById(groupSessionId)
                .orElseThrow(() -> new SessionSchedulingException("Group session #" + groupSessionId + " not found."));

        if (session.getStatus() != SessionStatus.SCHEDULED) {
            throw new SessionSchedulingException("Cannot join session with status: " + session.getStatus());
        }
        if (session.getHostStudentId() == studentId) {
            throw new SessionSchedulingException("You are the host of this group session.");
        }
        if (groupDAO.isParticipant(groupSessionId, studentId)) {
            throw new SessionSchedulingException("You are already registered for group session #" + groupSessionId);
        }
        if (session.getCurrentParticipants() >= session.getMaxCapacity()) {
            throw new SessionSchedulingException("Group session #" + groupSessionId + " has reached full capacity (" + session.getMaxCapacity() + ").");
        }

        boolean joined = groupDAO.addParticipant(groupSessionId, studentId);
        if (joined) {
            notificationService.sendNotification(session.getHostStudentId(), NotificationType.GROUP_ACTIVITY,
                    "New Group Participant",
                    "Student #" + studentId + " joined your group session '" + session.getTitle() + "'.");
        }
        return joined;
    }

    /**
     * Withdraws a student from a scheduled group session.
     */
    public boolean leaveGroupSession(int groupSessionId, int studentId) throws SessionSchedulingException {
        if (!groupDAO.isParticipant(groupSessionId, studentId)) {
            throw new SessionSchedulingException("You are not currently registered in group session #" + groupSessionId);
        }
        return groupDAO.removeParticipant(groupSessionId, studentId);
    }

    /**
     * Retrieves participant list for a group session.
     */
    public List<GroupParticipant> getParticipants(int groupSessionId) {
        return groupDAO.findParticipants(groupSessionId);
    }

    /**
     * Marks attendance for a participant (host only).
     */
    public boolean markAttendance(int groupSessionId, int hostStudentId, int participantStudentId, AttendanceStatus status)
            throws SessionSchedulingException {
        GroupSession session = groupDAO.findById(groupSessionId)
                .orElseThrow(() -> new SessionSchedulingException("Group session #" + groupSessionId + " not found."));
        if (session.getHostStudentId() != hostStudentId) {
            throw new SessionSchedulingException("Only the session host can mark attendance.");
        }
        return groupDAO.updateAttendance(groupSessionId, participantStudentId, status);
    }

    /**
     * Completes a group session and awards time credits to the host based on attendees.
     */
    public boolean completeGroupSession(int groupSessionId, int hostStudentId) throws SessionSchedulingException {
        GroupSession session = groupDAO.findById(groupSessionId)
                .orElseThrow(() -> new SessionSchedulingException("Group session #" + groupSessionId + " not found."));
        if (session.getHostStudentId() != hostStudentId) {
            throw new SessionSchedulingException("Only the host can complete group session #" + groupSessionId);
        }
        if (session.getStatus() != SessionStatus.SCHEDULED) {
            throw new SessionSchedulingException("Only SCHEDULED group sessions can be completed.");
        }

        boolean updated = groupDAO.updateGroupSessionStatus(groupSessionId, SessionStatus.COMPLETED);
        if (updated) {
            List<GroupParticipant> participants = groupDAO.findParticipants(groupSessionId);
            int attended = (int) participants.stream()
                    .filter(p -> p.getAttendanceStatus() == AttendanceStatus.ATTENDED)
                    .count();
            if (attended > 0) {
                timeBankService.awardGroupTeachingCredits(hostStudentId, groupSessionId, attended, session.getTitle());
            }
            for (GroupParticipant p : participants) {
                notificationService.sendNotification(p.getStudentId(), NotificationType.GROUP_ACTIVITY,
                        "Group Session Completed",
                        "Group session '" + session.getTitle() + "' has been marked completed.");
            }
        }
        return updated;
    }

    /**
     * Cancels a scheduled group session and notifies registered participants.
     */
    public boolean cancelGroupSession(int groupSessionId, int hostStudentId) throws SessionSchedulingException {
        GroupSession session = groupDAO.findById(groupSessionId)
                .orElseThrow(() -> new SessionSchedulingException("Group session #" + groupSessionId + " not found."));
        if (session.getHostStudentId() != hostStudentId) {
            throw new SessionSchedulingException("Only the host can cancel group session #" + groupSessionId);
        }
        boolean ok = groupDAO.updateGroupSessionStatus(groupSessionId, SessionStatus.CANCELLED);
        if (ok) {
            for (GroupParticipant p : groupDAO.findParticipants(groupSessionId)) {
                notificationService.sendNotification(p.getStudentId(), NotificationType.GROUP_ACTIVITY,
                        "Group Session Cancelled",
                        "Group session '" + session.getTitle() + "' has been cancelled by the host.");
            }
        }
        return ok;
    }
}
