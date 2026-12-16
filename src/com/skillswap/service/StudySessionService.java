package com.skillswap.service;

import java.sql.Timestamp;
import java.util.ArrayDeque;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import com.skillswap.dao.LearningRequestDAO;
import com.skillswap.dao.StudySessionDAO;
import com.skillswap.dao.impl.LearningRequestDAOImpl;
import com.skillswap.dao.impl.StudySessionDAOImpl;
import com.skillswap.exception.AvailabilityConflictException;
import com.skillswap.exception.InsufficientCreditsException;
import com.skillswap.exception.SessionSchedulingException;
import com.skillswap.exception.ValidationException;
import com.skillswap.model.LearningRequest;
import com.skillswap.model.NotificationType;
import com.skillswap.model.RequestStatus;
import com.skillswap.model.SessionStatus;
import com.skillswap.model.StudySession;
import com.skillswap.util.ConsoleFormatter;
import com.skillswap.util.ValidationUtil;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Session Management Service
 * Author: Khushi
 * Description: Manages scheduling, viewing, completing, and cancelling study sessions.
 *              Demonstrates:
 *              - Deque (ArrayDeque) for recent session history
 *              - TreeSet sorted by session timestamp for chronological upcoming schedules
 *              - State validation and error handling
 */
public class StudySessionService {

    private final StudySessionDAO sessionDAO;
    private final LearningRequestDAO requestDAO;
    private final AvailabilityService availabilityService;
    private final TimeBankService timeBankService;
    private final NotificationService notificationService;

    public StudySessionService() {
        this.sessionDAO = new StudySessionDAOImpl();
        this.requestDAO = new LearningRequestDAOImpl();
        this.availabilityService = new AvailabilityService();
        this.timeBankService = new TimeBankService();
        this.notificationService = new NotificationService();
    }

    public StudySessionService(StudySessionDAO sessionDAO, LearningRequestDAO requestDAO) {
        this.sessionDAO = sessionDAO;
        this.requestDAO = requestDAO;
        this.availabilityService = new AvailabilityService();
        this.timeBankService = new TimeBankService();
        this.notificationService = new NotificationService();
    }

    /**
     * Schedules a study session linked to an ACCEPTED learning request.
     */
    public StudySession scheduleSessionFromRequest(int requestId, int currentStudentId,
                                                  Timestamp scheduledTime, int durationMinutes,
                                                  String locationOrLink, String notes)
            throws SessionSchedulingException, ValidationException {

        ValidationUtil.requireNonEmpty(locationOrLink, "Meeting Location or Link");
        if (durationMinutes < 15 || durationMinutes > 240) {
            throw new ValidationException("Session duration must be between 15 and 240 minutes.");
        }

        Optional<LearningRequest> reqOpt = requestDAO.findById(requestId);
        if (reqOpt.isEmpty()) {
            throw new SessionSchedulingException("Learning request #" + requestId + " not found.");
        }

        LearningRequest req = reqOpt.get();
        if (req.getStatus() != RequestStatus.ACCEPTED) {
            throw new SessionSchedulingException("Sessions can only be scheduled for ACCEPTED learning requests. Current status: " + req.getStatus());
        }

        // Student must be either sender or receiver
        if (req.getSenderStudentId() != currentStudentId && req.getReceiverStudentId() != currentStudentId) {
            throw new SessionSchedulingException("You are not a participant in request #" + requestId);
        }

        // Determine teacher and learner
        // Sender requested to learn; Receiver accepted to teach
        int teacherId = req.getReceiverStudentId();
        int learnerId = req.getSenderStudentId();

        // Check scheduling conflicts for both participants
        try {
            availabilityService.checkSessionConflict(teacherId, scheduledTime, durationMinutes);
            availabilityService.checkSessionConflict(learnerId, scheduledTime, durationMinutes);
        } catch (AvailabilityConflictException e) {
            throw new SessionSchedulingException(e.getMessage());
        }

        StudySession session = new StudySession(
                0,
                requestId,
                teacherId,
                req.getReceiverName(),
                learnerId,
                req.getSenderName(),
                req.getSkillId(),
                req.getSkillName(),
                scheduledTime,
                durationMinutes,
                locationOrLink,
                SessionStatus.SCHEDULED,
                notes
        );

        int sessionId = sessionDAO.createSession(session);
        session.setSessionId(sessionId);

        notificationService.sendNotification(teacherId, NotificationType.SESSION_SCHEDULED,
                "Study Session Scheduled",
                "Session #" + sessionId + " for '" + req.getSkillName() + "' scheduled at " + scheduledTime);
        notificationService.sendNotification(learnerId, NotificationType.SESSION_SCHEDULED,
                "Study Session Scheduled",
                "Session #" + sessionId + " for '" + req.getSkillName() + "' scheduled at " + scheduledTime);

        return session;
    }

    /**
     * Direct scheduling without previous request (ad-hoc study session).
     */
    public StudySession scheduleDirectSession(int teacherId, int learnerId, int skillId,
                                              Timestamp scheduledTime, int durationMinutes,
                                              String locationOrLink, String notes)
            throws SessionSchedulingException, ValidationException {

        if (teacherId == learnerId) {
            throw new SessionSchedulingException("Teacher and learner cannot be the same student.");
        }
        ValidationUtil.requireNonEmpty(locationOrLink, "Meeting Location or Link");

        try {
            availabilityService.checkSessionConflict(teacherId, scheduledTime, durationMinutes);
            availabilityService.checkSessionConflict(learnerId, scheduledTime, durationMinutes);
        } catch (AvailabilityConflictException e) {
            throw new SessionSchedulingException(e.getMessage());
        }

        StudySession session = new StudySession();
        session.setTeacherStudentId(teacherId);
        session.setLearnerStudentId(learnerId);
        session.setSkillId(skillId);
        session.setScheduledTime(scheduledTime);
        session.setDurationMinutes(durationMinutes);
        session.setLocationOrLink(locationOrLink);
        session.setStatus(SessionStatus.SCHEDULED);
        session.setNotes(notes);

        int sessionId = sessionDAO.createSession(session);
        session.setSessionId(sessionId);

        notificationService.sendNotification(learnerId, NotificationType.SESSION_SCHEDULED,
                "New Direct Study Session",
                "Session #" + sessionId + " scheduled at " + scheduledTime + " (" + locationOrLink + ").");

        return session;
    }

    /**
     * Marks a scheduled session as COMPLETED and processes Time-Banking credits.
     */
    public boolean completeSession(int sessionId, int studentId, String completionNotes)
            throws SessionSchedulingException {

        StudySession session = getAuthorizedSession(sessionId, studentId);
        if (session.getStatus() != SessionStatus.SCHEDULED) {
            throw new SessionSchedulingException("Only SCHEDULED sessions can be marked COMPLETED. Current status: " + session.getStatus());
        }

        boolean completed = sessionDAO.updateStatus(sessionId, SessionStatus.COMPLETED, completionNotes);
        if (completed) {
            try {
                timeBankService.processSessionCredits(
                        session.getTeacherStudentId(),
                        session.getLearnerStudentId(),
                        sessionId,
                        session.getDurationMinutes(),
                        session.getSkillName()
                );
            } catch (InsufficientCreditsException | ValidationException e) {
                ConsoleFormatter.printInfo("Time Bank Note: " + e.getMessage());
            }
        }
        return completed;
    }

    /**
     * Cancels a scheduled session.
     */
    public boolean cancelSession(int sessionId, int studentId, String reason)
            throws SessionSchedulingException {

        StudySession session = getAuthorizedSession(sessionId, studentId);
        if (session.getStatus() != SessionStatus.SCHEDULED) {
            throw new SessionSchedulingException("Only SCHEDULED sessions can be cancelled. Current status: " + session.getStatus());
        }

        return sessionDAO.updateStatus(sessionId, SessionStatus.CANCELLED, "Cancelled: " + reason);
    }

    /**
     * Retrieves upcoming sessions ordered chronologically in a TreeSet.
     */
    public Set<StudySession> getUpcomingSessionsSorted(int studentId) {
        List<StudySession> list = sessionDAO.findUpcomingSessions(studentId);
        // TreeSet with Comparator ordering by scheduledTime ascending
        Set<StudySession> sortedSessions = new TreeSet<>(
                Comparator.comparing(StudySession::getScheduledTime)
                          .thenComparingInt(StudySession::getSessionId)
        );
        sortedSessions.addAll(list);
        return sortedSessions;
    }

    /**
     * Retrieves recent completed sessions as a Deque for inspection.
     */
    public Deque<StudySession> getRecentCompletedSessions(int studentId) {
        List<StudySession> completed = sessionDAO.findCompletedSessions(studentId);
        return new ArrayDeque<>(completed);
    }

    /**
     * Retrieves all sessions for student.
     */
    public List<StudySession> getAllSessionsForStudent(int studentId) {
        return sessionDAO.findSessionsByStudentId(studentId);
    }

    /**
     * Finds session by ID.
     */
    public Optional<StudySession> getSessionById(int sessionId) {
        return sessionDAO.findById(sessionId);
    }

    private StudySession getAuthorizedSession(int sessionId, int studentId) throws SessionSchedulingException {
        Optional<StudySession> opt = sessionDAO.findById(sessionId);
        if (opt.isEmpty()) {
            throw new SessionSchedulingException("Study session #" + sessionId + " was not found.");
        }
        StudySession s = opt.get();
        if (s.getTeacherStudentId() != studentId && s.getLearnerStudentId() != studentId) {
            throw new SessionSchedulingException("You are not an authorized participant in session #" + sessionId);
        }
        return s;
    }
}
