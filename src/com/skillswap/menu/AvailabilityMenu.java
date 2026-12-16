package com.skillswap.menu;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import com.skillswap.exception.AvailabilityConflictException;
import com.skillswap.exception.ValidationException;
import com.skillswap.model.MatchingPreference;
import com.skillswap.model.SkillLevel;
import com.skillswap.model.Student;
import com.skillswap.model.StudentAvailability;
import com.skillswap.service.AuthService;
import com.skillswap.service.AvailabilityService;
import com.skillswap.util.ConsoleFormatter;
import com.skillswap.util.InputReader;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Student Availability & Matching Preferences Menu UI
 * Author: Priyanshi
 * Description: Console menu for managing weekly availability slots, checking scheduling
 *              conflicts, and updating personalized matching preferences.
 */
public class AvailabilityMenu {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final AuthService authService;
    private final AvailabilityService availabilityService;

    public AvailabilityMenu(AuthService authService, AvailabilityService availabilityService) {
        this.authService = authService;
        this.availabilityService = availabilityService;
    }

    public void displayMenu() {
        boolean back = false;
        while (!back) {
            ConsoleFormatter.printSectionHeader("AVAILABILITY & MATCHING PREFERENCES");
            System.out.println("1. View My Weekly Availability Slots");
            System.out.println("2. Add a Weekly Availability Slot");
            System.out.println("3. Remove an Availability Slot");
            System.out.println("4. View / Update My Skill Matching Preferences");
            System.out.println("5. Check a Date/Time Slot for Scheduling Conflicts");
            System.out.println("6. Back to Main Dashboard");
            ConsoleFormatter.printDivider();

            int choice = InputReader.readInt("Select option (1-6): ", 1, 6);
            switch (choice) {
                case 1 -> viewAvailability();
                case 2 -> addSlot();
                case 3 -> removeSlot();
                case 4 -> managePreferences();
                case 5 -> checkConflict();
                case 6 -> back = true;
            }
        }
    }

    private void viewAvailability() {
        Student current = authService.getCurrentStudent();
        ConsoleFormatter.printSectionHeader("MY WEEKLY AVAILABILITY");
        List<StudentAvailability> slots = availabilityService.getWeeklyAvailability(current.getUserId());

        String[] headers = {"Slot ID", "Day of Week", "Start Time", "End Time", "Preferred Mode"};
        List<String[]> rows = new ArrayList<>();
        for (StudentAvailability s : slots) {
            rows.add(new String[]{
                    String.valueOf(s.getAvailabilityId()),
                    s.getDayOfWeek(),
                    String.valueOf(s.getStartTime()),
                    String.valueOf(s.getEndTime()),
                    s.getPreferredMode()
            });
        }
        ConsoleFormatter.printTable(headers, rows);
    }

    private void addSlot() {
        Student current = authService.getCurrentStudent();
        ConsoleFormatter.printSectionHeader("ADD WEEKLY AVAILABILITY SLOT");
        String day = InputReader.readString("Day of Week (MONDAY - SUNDAY): ");
        String start = InputReader.readString("Start Time (24h HH:mm, e.g., 16:00): ");
        String end = InputReader.readString("End Time (24h HH:mm, e.g., 18:00): ");
        String mode = InputReader.readOptionalString("Preferred Mode (ONLINE / IN_PERSON / ANY)", "ANY");

        try {
            StudentAvailability created = availabilityService.addAvailabilitySlot(
                    current.getUserId(), day, start, end, mode);
            ConsoleFormatter.printSuccess("Added slot #" + created.getAvailabilityId() + ": " + created);
        } catch (ValidationException | AvailabilityConflictException e) {
            ConsoleFormatter.printError(e.getMessage());
        }
    }

    private void removeSlot() {
        Student current = authService.getCurrentStudent();
        viewAvailability();
        int id = InputReader.readInt("Enter Slot ID to remove: ", 1, 100000);
        if (availabilityService.removeAvailabilitySlot(id, current.getUserId())) {
            ConsoleFormatter.printSuccess("Availability slot #" + id + " removed.");
        } else {
            ConsoleFormatter.printError("Slot #" + id + " was not found.");
        }
    }

    private void managePreferences() {
        Student current = authService.getCurrentStudent();
        MatchingPreference pref = availabilityService.getMatchingPreferences(current.getUserId());
        ConsoleFormatter.printSectionHeader("CURRENT MATCHING PREFERENCES");
        System.out.println("Preferred Session Mode   : " + pref.getPreferredMode());
        System.out.println("Prefer Same Department   : " + pref.isPreferSameDepartment());
        System.out.println("Minimum Teacher Level    : " + pref.getMinTeacherLevel());
        ConsoleFormatter.printDivider();

        if (!InputReader.readBoolean("Update these preferences?")) {
            return;
        }

        String mode = InputReader.readOptionalString("Preferred Mode (ONLINE / IN_PERSON / ANY)", pref.getPreferredMode());
        boolean sameDept = InputReader.readBoolean("Prefer peers from your department?");

        System.out.println("Minimum Teacher Level: 1=BEGINNER, 2=INTERMEDIATE, 3=ADVANCED, 4=EXPERT");
        int lvlChoice = InputReader.readInt("Select (1-4): ", 1, 4);
        SkillLevel minLevel = switch (lvlChoice) {
            case 1 -> SkillLevel.BEGINNER;
            case 2 -> SkillLevel.INTERMEDIATE;
            case 3 -> SkillLevel.ADVANCED;
            default -> SkillLevel.EXPERT;
        };

        if (availabilityService.saveMatchingPreferences(current.getUserId(), mode, sameDept, minLevel)) {
            ConsoleFormatter.printSuccess("Matching preferences updated!");
        }
    }

    private void checkConflict() {
        Student current = authService.getCurrentStudent();
        String dtStr = InputReader.readString("Enter Date & Time to check (yyyy-MM-dd HH:mm): ");
        try {
            LocalDateTime ldt = LocalDateTime.parse(dtStr.trim(), DATE_TIME_FORMATTER);
            int duration = InputReader.readInt("Duration in minutes (15-240): ", 15, 240);
            availabilityService.checkSessionConflict(current.getUserId(), Timestamp.valueOf(ldt), duration);
            ConsoleFormatter.printSuccess("No scheduling conflicts found! This time slot is FREE.");
        } catch (DateTimeParseException e) {
            ConsoleFormatter.printError("Invalid format! Use yyyy-MM-dd HH:mm.");
        } catch (AvailabilityConflictException e) {
            ConsoleFormatter.printError(e.getMessage());
        }
    }
}
