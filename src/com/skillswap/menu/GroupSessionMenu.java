package com.skillswap.menu;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import com.skillswap.exception.SessionSchedulingException;
import com.skillswap.exception.ValidationException;
import com.skillswap.model.AttendanceStatus;
import com.skillswap.model.GroupParticipant;
import com.skillswap.model.GroupSession;
import com.skillswap.model.Student;
import com.skillswap.service.AuthService;
import com.skillswap.service.GroupSessionService;
import com.skillswap.util.ConsoleFormatter;
import com.skillswap.util.InputReader;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Group Learning Sessions Menu UI
 * Author: Khushi
 * Description: Console UI for hosting multi-student group workshops, joining sessions,
 *              managing capacity, and tracking participant attendance.
 */
public class GroupSessionMenu {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final AuthService authService;
    private final GroupSessionService groupService;

    public GroupSessionMenu(AuthService authService, GroupSessionService groupService) {
        this.authService = authService;
        this.groupService = groupService;
    }

    public void displayMenu() {
        boolean back = false;
        while (!back) {
            ConsoleFormatter.printSectionHeader("GROUP LEARNING SESSIONS");
            System.out.println("1. Browse Upcoming Group Learning Sessions");
            System.out.println("2. Host a New Group Learning Session");
            System.out.println("3. Join a Group Session");
            System.out.println("4. Leave a Group Session");
            System.out.println("5. View My Hosted & Joined Group Sessions");
            System.out.println("6. View Participants & Mark Attendance (Host Only)");
            System.out.println("7. Complete Group Session & Earn Credits (Host Only)");
            System.out.println("8. Cancel a Group Session (Host Only)");
            System.out.println("9. Back to Main Dashboard");
            ConsoleFormatter.printDivider();

            int choice = InputReader.readInt("Select option (1-9): ", 1, 9);
            switch (choice) {
                case 1 -> browseUpcoming();
                case 2 -> createGroupSession();
                case 3 -> joinGroupSession();
                case 4 -> leaveGroupSession();
                case 5 -> viewMySessions();
                case 6 -> manageAttendance();
                case 7 -> completeGroupSession();
                case 8 -> cancelGroupSession();
                case 9 -> back = true;
            }
        }
    }

    private void browseUpcoming() {
        ConsoleFormatter.printSectionHeader("UPCOMING GROUP LEARNING SESSIONS");
        renderTable(groupService.getUpcomingGroupSessions());
    }

    private void createGroupSession() {
        Student current = authService.getCurrentStudent();
        ConsoleFormatter.printSectionHeader("HOST A GROUP LEARNING SESSION");

        int skillId = InputReader.readInt("Enter Skill ID you will teach: ", 1, 10000);
        String title = InputReader.readString("Enter Session Title: ");
        String desc = InputReader.readOptionalString("Description", "Interactive peer workshop");

        String dtStr = InputReader.readString("Scheduled Date & Time (yyyy-MM-dd HH:mm): ");
        Timestamp time;
        try {
            time = Timestamp.valueOf(LocalDateTime.parse(dtStr.trim(), DATE_TIME_FORMATTER));
        } catch (DateTimeParseException e) {
            ConsoleFormatter.printError("Invalid date format. Use yyyy-MM-dd HH:mm.");
            return;
        }

        int duration = InputReader.readInt("Duration (minutes, 15-240): ", 15, 240);
        String location = InputReader.readString("Location or Meeting Link: ");
        int maxCap = InputReader.readInt("Maximum Participant Capacity (2-100): ", 2, 100);

        try {
            GroupSession created = groupService.createGroupSession(
                    current.getUserId(), skillId, title, desc, time, duration, location, maxCap);
            ConsoleFormatter.printSuccess("Group session #" + created.getGroupSessionId() + " created!");
        } catch (SessionSchedulingException | ValidationException e) {
            ConsoleFormatter.printError(e.getMessage());
        }
    }

    private void joinGroupSession() {
        Student current = authService.getCurrentStudent();
        browseUpcoming();
        int gsId = InputReader.readInt("Enter Group Session ID to join: ", 1, 100000);
        try {
            if (groupService.joinGroupSession(gsId, current.getUserId())) {
                ConsoleFormatter.printSuccess("Registered for Group Session #" + gsId + "!");
            }
        } catch (SessionSchedulingException e) {
            ConsoleFormatter.printError(e.getMessage());
        }
    }

    private void leaveGroupSession() {
        Student current = authService.getCurrentStudent();
        viewMySessions();
        int gsId = InputReader.readInt("Enter Group Session ID to leave: ", 1, 100000);
        try {
            if (groupService.leaveGroupSession(gsId, current.getUserId())) {
                ConsoleFormatter.printSuccess("You have left Group Session #" + gsId + ".");
            }
        } catch (SessionSchedulingException e) {
            ConsoleFormatter.printError(e.getMessage());
        }
    }

    private void viewMySessions() {
        Student current = authService.getCurrentStudent();
        ConsoleFormatter.printSectionHeader("MY GROUP LEARNING SESSIONS");
        renderTable(groupService.getMyGroupSessions(current.getUserId()));
    }

    private void manageAttendance() {
        Student current = authService.getCurrentStudent();
        viewMySessions();
        int gsId = InputReader.readInt("Enter Group Session ID to manage participants: ", 1, 100000);

        List<GroupParticipant> participants = groupService.getParticipants(gsId);
        ConsoleFormatter.printSectionHeader("PARTICIPANTS FOR GROUP SESSION #" + gsId);
        String[] headers = {"Student ID", "Name", "Roll No", "Attendance"};
        List<String[]> rows = new ArrayList<>();
        for (GroupParticipant p : participants) {
            rows.add(new String[]{
                    String.valueOf(p.getStudentId()),
                    p.getStudentName(),
                    p.getRollNumber(),
                    p.getAttendanceStatus().name()
            });
        }
        ConsoleFormatter.printTable(headers, rows);

        if (participants.isEmpty() || !InputReader.readBoolean("Mark attendance for a participant?")) {
            return;
        }

        int studentId = InputReader.readInt("Enter Participant Student ID: ", 1, 100000);
        System.out.println("Select Status: 1=ATTENDED, 2=ABSENT, 3=REGISTERED");
        int stChoice = InputReader.readInt("Select (1-3): ", 1, 3);
        AttendanceStatus status = switch (stChoice) {
            case 1 -> AttendanceStatus.ATTENDED;
            case 2 -> AttendanceStatus.ABSENT;
            default -> AttendanceStatus.REGISTERED;
        };

        try {
            if (groupService.markAttendance(gsId, current.getUserId(), studentId, status)) {
                ConsoleFormatter.printSuccess("Attendance updated to " + status + " for Student #" + studentId);
            } else {
                ConsoleFormatter.printError("Participant not found in this group session.");
            }
        } catch (SessionSchedulingException e) {
            ConsoleFormatter.printError(e.getMessage());
        }
    }

    private void completeGroupSession() {
        Student current = authService.getCurrentStudent();
        viewMySessions();
        int gsId = InputReader.readInt("Enter Group Session ID to mark COMPLETED: ", 1, 100000);
        try {
            if (groupService.completeGroupSession(gsId, current.getUserId())) {
                ConsoleFormatter.printSuccess("Group Session #" + gsId + " completed!");
            }
        } catch (SessionSchedulingException e) {
            ConsoleFormatter.printError(e.getMessage());
        }
    }

    private void cancelGroupSession() {
        Student current = authService.getCurrentStudent();
        viewMySessions();
        int gsId = InputReader.readInt("Enter Group Session ID to CANCEL: ", 1, 100000);
        try {
            if (groupService.cancelGroupSession(gsId, current.getUserId())) {
                ConsoleFormatter.printSuccess("Group Session #" + gsId + " cancelled.");
            }
        } catch (SessionSchedulingException e) {
            ConsoleFormatter.printError(e.getMessage());
        }
    }

    private void renderTable(List<GroupSession> list) {
        String[] headers = {"ID", "Title", "Skill", "Host", "Scheduled Time", "Seats", "Location/Link", "Status"};
        List<String[]> rows = new ArrayList<>();
        for (GroupSession gs : list) {
            rows.add(new String[]{
                    String.valueOf(gs.getGroupSessionId()),
                    gs.getTitle(),
                    gs.getSkillName(),
                    gs.getHostName(),
                    String.valueOf(gs.getScheduledTime()),
                    gs.getCurrentParticipants() + "/" + gs.getMaxCapacity(),
                    gs.getLocationOrLink(),
                    gs.getStatus().name()
            });
        }
        ConsoleFormatter.printTable(headers, rows);
    }
}
