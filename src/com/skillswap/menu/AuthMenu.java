package com.skillswap.menu;

import com.skillswap.exception.AuthenticationException;
import com.skillswap.exception.ValidationException;
import com.skillswap.model.Student;
import com.skillswap.service.AuthService;
import com.skillswap.util.ConsoleFormatter;
import com.skillswap.util.InputReader;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Registration & Login Menu UI
 * Author: Kuvam
 * Description: Console menu for student registration, login credentials, and session state.
 */
public class AuthMenu {

    private final AuthService authService;

    public AuthMenu(AuthService authService) {
        this.authService = authService;
    }

    /**
     * Handles student registration interaction.
     */
    public Student handleRegistration() {
        ConsoleFormatter.printSectionHeader("STUDENT REGISTRATION");
        System.out.println("Please provide your academic and account details:\n");

        try {
            String username = InputReader.readString("Choose Username (3-20 characters): ");
            String password = InputReader.readString("Choose Password (min 6 characters): ");
            String fullName = InputReader.readString("Enter Full Name: ");
            String email = InputReader.readString("Enter College Email: ");
            String phone = InputReader.readString("Enter 10-Digit Mobile Number: ");
            String rollNumber = InputReader.readString("Enter University Roll Number: ");
            String department = InputReader.readString("Enter Academic Department (e.g., Computer Science): ");
            int semester = InputReader.readInt("Enter Current Semester (1-8): ", 1, 8);
            String bio = InputReader.readOptionalString("Enter Short Bio / Learning Goals", "Eager to learn and share skills");

            Student student = authService.registerStudent(username, password, fullName, email,
                    phone, rollNumber, department, semester, bio);

            ConsoleFormatter.printSuccess("Registration completed successfully for " + student.getFullName() + "!");
            ConsoleFormatter.printInfo("You can now log in using your username and password.");
            return student;
        } catch (ValidationException e) {
            ConsoleFormatter.printError(e.getMessage());
        } catch (Exception e) {
            ConsoleFormatter.printError("Unexpected registration failure: " + e.getMessage());
        }
        return null;
    }

    /**
     * Handles student login interaction.
     */
    public Student handleLogin() {
        ConsoleFormatter.printSectionHeader("STUDENT LOGIN");
        System.out.println("Sign in to your SkillSwap account:\n");

        try {
            String username = InputReader.readString("Enter Username: ");
            String password = InputReader.readString("Enter Password: ");

            Student student = authService.login(username, password);
            ConsoleFormatter.printSuccess("Welcome back, " + student.getFullName() + "! Successfully signed in.");
            return student;
        } catch (AuthenticationException | ValidationException e) {
            ConsoleFormatter.printError(e.getMessage());
        } catch (Exception e) {
            ConsoleFormatter.printError("Login failure: " + e.getMessage());
        }
        return null;
    }
}
