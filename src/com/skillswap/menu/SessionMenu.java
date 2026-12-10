package com.skillswap.menu;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Set;
import com.skillswap.exception.SessionSchedulingException;
import com.skillswap.exception.ValidationException;
import com.skillswap.model.Student;
import com.skillswap.model.StudySession;
import com.skillswap.service.AuthService;
import com.skillswap.service.StudySessionService;
import com.skillswap.util.ConsoleFormatter;
import com.skillswap.util.InputReader;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Session Management Menu UI
 * Author: Khushi
 * Description: Console UI for scheduling sessions for accepted requests,
 *              viewing upcoming calendar sessions, completing, and cancelling sessions.
 */
public class SessionMenu {

    private final AuthService authService;
    private final StudySessionService sessionService;
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public SessionMenu(AuthService authService, StudySessionService sessionService) {
        this.authService = authService;
        this.sessionService = sessionService;
    }

    public void displayMenu() {
        boolean back = false;
        while (!back) {
            ConsoleFormatter.printSectionHeader("STUDY SESSION MANAGEMENT");
            System.out.println("1. Schedule Session for an Accepted Learning Request");
            System.out.println("2. Schedule a Direct Study Session (Ad-Hoc)");
            System.out.println("3. View Upcoming Scheduled Sessions (Chronological TreeSet)");
            System.out.println("4. Mark a Session as COMPLETED");
            System.out.println("5. Cancel a Scheduled Session");
            System.out.println("6. View Recent Completed Sessions (Deque History)");
            System.out.println("7. View All My Sessions (Full Timeline)");
            System.out.println("8. Back to Main Dashboard");
            ConsoleFormatter.printDivider();

            int choice = InputReader.readInt("Select option (1-8): ", 1, 8);
            switch (choice) {
                case 1 -> scheduleFromRequest();
                case 2 -> scheduleDirect();
                case 3 -> viewUpcomingTreeSet();
                case 4 -> completeSession();
                case 5 -> cancelSession();
                case 6 -> viewCompletedDeque();
                case 7 -> viewAllSessions();
                case 8 -> back = true;
            }
        }
    }

    private void scheduleFromRequest() {
        Student current = authService.getCurrentStudent();
        ConsoleFormatter.printSectionHeader("SCHEDULE SESSION FROM ACCEPTED REQUEST");

        int reqId = InputReader.readInt("Enter Accepted Request ID: ", 1, 100000);
        Timestamp scheduledTime = promptDateTime();
        if (scheduledTime == null) return;

        int duration = InputReader.readInt("Enter Duration in minutes (15-240) [60]: ", 15, 240);
        String location = InputReader.readString("Enter Meeting Location or Link (e.g., Library Lab 2 / meet.google.com/abc): ");
        String notes = InputReader.readOptionalString("Enter Agenda Notes", "Cover syllabus fundamentals and exercises");

        try {
            StudySession session = sessionService.scheduleSessionFromRequest(reqId, current.getUserId(),
                    scheduledTime, duration, location, notes);
            ConsoleFormatter.printSuccess("Study session #" + session.getSessionId() + " successfully scheduled!");
        } catch (SessionSchedulingException | ValidationException e) {
            ConsoleFormatter.printError(e.getMessage());
        }
    }

    private void scheduleDirect() {
        Student current = authService.getCurrentStudent();
        ConsoleFormatter.printSectionHeader("SCHEDULE DIRECT STUDY SESSION");

        int learnerId = InputReader.readInt("Enter Learner Student ID: ", 1, 10000);
        int skillId = InputReader.readInt("Enter Skill ID: ", 1, 10000);
        Timestamp scheduledTime = promptDateTime();
        if (scheduledTime == null) return;

        int duration = InputReader.readInt("Enter Duration in minutes (15-240): ", 15, 240);
        String location = InputReader.readString("Enter Meeting Location or URL: ");
        String notes = InputReader.readOptionalString("Notes", "Peer tutoring session");

        try {
            StudySession session = sessionService.scheduleDirectSession(current.getUserId(), learnerId,
                    skillId, scheduledTime, duration, location, notes);
            ConsoleFormatter.printSuccess("Direct session #" + session.getSessionId() + " scheduled!");
        } catch (SessionSchedulingException | ValidationException e) {
            ConsoleFormatter.printError(e.getMessage());
        }
    }

    private void viewUpcomingTreeSet() {
        Student current = authService.getCurrentStudent();
        ConsoleFormatter.printSectionHeader("UPCOMING SESSIONS (CHRONOLOGICAL CALENDAR)");

        Set<StudySession> upcoming = sessionService.getUpcomingSessionsSorted(current.getUserId());
        renderSessionTable(new ArrayList<>(upcoming));
    }

    private void completeSession() {
        Student current = authService.getCurrentStudent();
        viewUpcomingTreeSet();

        int sessionId = InputReader.readInt("Enter Session ID to mark COMPLETED: ", 1, 100000);
        String notes = InputReader.readString("Enter session summary / topics covered: ");

        try {
            boolean ok = sessionService.completeSession(sessionId, current.getUserId(), notes);
            if (ok) {
                ConsoleFormatter.printSuccess("Session #" + sessionId + " marked as COMPLETED! You can now rate this session.");
            }
        } catch (SessionSchedulingException e) {
            ConsoleFormatter.printError(e.getMessage());
        }
    }

    private void cancelSession() {
        Student current = authService.getCurrentStudent();
        viewUpcomingTreeSet();

        int sessionId = InputReader.readInt("Enter Session ID to CANCEL: ", 1, 100000);
        String reason = InputReader.readString("Enter reason for cancellation: ");

        try {
            boolean ok = sessionService.cancelSession(sessionId, current.getUserId(), reason);
            if (ok) {
                ConsoleFormatter.printSuccess("Session #" + sessionId + " has been CANCELLED.");
            }
        } catch (SessionSchedulingException e) {
            ConsoleFormatter.printError(e.getMessage());
        }
    }

    private void viewCompletedDeque() {
        Student current = authService.getCurrentStudent();
        ConsoleFormatter.printSectionHeader("RECENT COMPLETED SESSIONS (DEQUE HISTORY)");

        Deque<StudySession> deque = sessionService.getRecentCompletedSessions(current.getUserId());
        renderSessionTable(new ArrayList<>(deque));
    }

    private void viewAllSessions() {
        Student current = authService.getCurrentStudent();
        ConsoleFormatter.printSectionHeader("ALL STUDY SESSIONS HISTORY");

        List<StudySession> all = sessionService.getAllSessionsForStudent(current.getUserId());
        renderSessionTable(all);
    }

    private void renderSessionTable(List<StudySession> list) {
        String[] headers = {"Session ID", "Teacher", "Learner", "Skill", "Scheduled Time", "Mins", "Location/Link", "Status"};
        List<String[]> rows = new ArrayList<>();
        for (StudySession s : list) {
            rows.add(new String[]{
                    String.valueOf(s.getSessionId()),
                    s.getTeacherName(),
                    s.getLearnerName(),
                    s.getSkillName(),
                    String.valueOf(s.getScheduledTime()),
                    String.valueOf(s.getDurationMinutes()),
                    s.getLocationOrLink(),
                    s.getStatus().name()
            });
        }
        ConsoleFormatter.printTable(headers, rows);
    }

    private Timestamp promptDateTime() {
        System.out.println("Enter scheduled date & time in format 'yyyy-MM-dd HH:mm'");
        System.out.println("Example: 2026-11-28 17:00");
        String input = InputReader.readString("Date & Time: ");
        try {
            LocalDateTime ldt = LocalDateTime.parse(input, DATE_TIME_FORMATTER);
            return Timestamp.valueOf(ldt);
        } catch (DateTimeParseException e) {
            ConsoleFormatter.printError("Invalid format! Please use yyyy-MM-dd HH:mm (e.g., 2026-11-28 17:00).");
            return null;
        }
    }
}
