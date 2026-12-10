package com.skillswap.menu;

import java.util.Optional;
import com.skillswap.exception.ValidationException;
import com.skillswap.model.Student;
import com.skillswap.service.AuthService;
import com.skillswap.service.StudentProfileService;
import com.skillswap.util.ConsoleFormatter;
import com.skillswap.util.InputReader;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Student Profile Menu UI
 * Author: Kuvam
 * Description: Console menu for viewing and modifying student profile details.
 */
public class ProfileMenu {

    private final AuthService authService;
    private final StudentProfileService profileService;

    public ProfileMenu(AuthService authService, StudentProfileService profileService) {
        this.authService = authService;
        this.profileService = profileService;
    }

    /**
     * Displays profile menu loop.
     */
    public void displayMenu() {
        boolean back = false;
        while (!back) {
            ConsoleFormatter.printSectionHeader("MY PROFILE MANAGEMENT");
            System.out.println("1. View My Complete Profile");
            System.out.println("2. Edit My Profile (Name, Phone, Department, Semester, Bio)");
            System.out.println("3. Back to Main Dashboard");
            ConsoleFormatter.printDivider();

            int choice = InputReader.readInt("Select option (1-3): ", 1, 3);
            switch (choice) {
                case 1 -> viewProfile();
                case 2 -> editProfile();
                case 3 -> back = true;
            }
        }
    }

    private void viewProfile() {
        Student current = authService.getCurrentStudent();
        Optional<Student> fresh = profileService.getProfile(current.getUserId());
        if (fresh.isPresent()) {
            Student s = fresh.get();
            ConsoleFormatter.printSectionHeader("ACADEMIC PROFILE DETAILS");
            System.out.printf("%-20s: %s%n", "Full Name", s.getFullName());
            System.out.printf("%-20s: %s%n", "Username", s.getUsername());
            System.out.printf("%-20s: %s%n", "Roll Number", s.getRollNumber());
            System.out.printf("%-20s: %s%n", "College Email", s.getEmail());
            System.out.printf("%-20s: %s%n", "Mobile Phone", s.getPhone());
            System.out.printf("%-20s: %s%n", "Department", s.getDepartment());
            System.out.printf("%-20s: %d%n", "Current Semester", s.getSemester());
            System.out.printf("%-20s: %s%n", "Member Since", s.getCreatedAt());
            System.out.printf("%-20s: %s%n", "Bio / Goals", s.getBio());
            ConsoleFormatter.printDivider();
        } else {
            ConsoleFormatter.printError("Could not refresh profile details.");
        }
    }

    private void editProfile() {
        Student current = authService.getCurrentStudent();
        ConsoleFormatter.printSectionHeader("EDIT PROFILE");
        System.out.println("Press Enter to keep the existing value in brackets [ ].\n");

        try {
            String newName = InputReader.readOptionalString("Full Name", current.getFullName());
            String newPhone = InputReader.readOptionalString("Phone Number", current.getPhone());
            String newDept = InputReader.readOptionalString("Department", current.getDepartment());
            int newSem = InputReader.readInt("Current Semester (1-8) [" + current.getSemester() + "]: ", 1, 8);
            String newBio = InputReader.readOptionalString("Bio / Learning Goals", current.getBio());

            boolean updated = profileService.updateProfile(current, newName, newPhone, newDept, newSem, newBio);
            if (updated) {
                authService.refreshSession(current);
                ConsoleFormatter.printSuccess("Profile updated successfully!");
            } else {
                ConsoleFormatter.printError("Failed to update profile in database.");
            }
        } catch (ValidationException e) {
            ConsoleFormatter.printError("Validation Error: " + e.getMessage());
        }
    }
}
