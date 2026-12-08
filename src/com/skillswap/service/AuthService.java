package com.skillswap.service;

import java.util.Optional;
import com.skillswap.dao.StudentProfileDAO;
import com.skillswap.dao.UserDAO;
import com.skillswap.dao.impl.StudentProfileDAOImpl;
import com.skillswap.dao.impl.UserDAOImpl;
import com.skillswap.exception.AuthenticationException;
import com.skillswap.exception.ValidationException;
import com.skillswap.model.Student;
import com.skillswap.model.User;
import com.skillswap.util.ValidationUtil;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Registration & Login Service
 * Author: Kuvam
 * Description: Business logic for student registration, login verification, duplicate checks,
 *              and session tracking. Demonstrates custom exception handling and validation.
 */
public class AuthService {

    private final UserDAO userDAO;
    private final StudentProfileDAO studentProfileDAO;
    private Student currentStudent; // Active logged-in session

    public AuthService() {
        this.userDAO = new UserDAOImpl();
        this.studentProfileDAO = new StudentProfileDAOImpl();
    }

    public AuthService(UserDAO userDAO, StudentProfileDAO studentProfileDAO) {
        this.userDAO = userDAO;
        this.studentProfileDAO = studentProfileDAO;
    }

    /**
     * Registers a new student account with validation and duplicate prevention.
     */
    public Student registerStudent(String username, String password, String fullName,
                                   String email, String phone, String rollNumber,
                                   String department, int semester, String bio)
            throws ValidationException {

        // Validate all fields
        ValidationUtil.validateUsername(username);
        ValidationUtil.validatePassword(password);
        ValidationUtil.requireNonEmpty(fullName, "Full Name");
        ValidationUtil.validateEmail(email);
        ValidationUtil.validatePhone(phone);
        ValidationUtil.validateRollNumber(rollNumber);
        ValidationUtil.requireNonEmpty(department, "Department");
        ValidationUtil.validateSemester(semester);

        // Check duplicates
        if (userDAO.existsByUsername(username)) {
            throw new ValidationException("Username '" + username + "' is already registered. Please choose another.");
        }
        if (userDAO.existsByEmail(email)) {
            throw new ValidationException("Email '" + email + "' is already registered with another account.");
        }
        if (studentProfileDAO.existsByRollNumber(rollNumber)) {
            throw new ValidationException("Roll Number '" + rollNumber + "' is already registered.");
        }

        // Create student entity
        Student student = new Student(0, username, password, fullName, email, phone,
                rollNumber, department, semester, bio);

        // Persist User record
        int userId = userDAO.createUser(student);
        student.setUserId(userId);

        // Persist Student academic profile
        studentProfileDAO.createStudentProfile(student);

        return student;
    }

    /**
     * Authenticates student credentials and establishes session.
     */
    public Student login(String username, String password) throws AuthenticationException, ValidationException {
        ValidationUtil.requireNonEmpty(username, "Username");
        ValidationUtil.requireNonEmpty(password, "Password");

        Optional<User> userOpt = userDAO.findByUsername(username);
        if (userOpt.isEmpty()) {
            throw new AuthenticationException("Invalid username or password.");
        }

        User user = userOpt.get();
        // Verify password
        if (!user.getPasswordHash().equals(password)) {
            throw new AuthenticationException("Invalid username or password.");
        }

        // Load full student profile
        Optional<Student> studentOpt = studentProfileDAO.findById(user.getUserId());
        if (studentOpt.isEmpty()) {
            throw new AuthenticationException("Student profile record not found for user ID: " + user.getUserId());
        }

        this.currentStudent = studentOpt.get();
        return this.currentStudent;
    }

    /**
     * Logs out the current student session.
     */
    public void logout() {
        this.currentStudent = null;
    }

    /**
     * Checks if a session is currently active.
     */
    public boolean isLoggedIn() {
        return this.currentStudent != null;
    }

    /**
     * Returns the active student session.
     */
    public Student getCurrentStudent() {
        return currentStudent;
    }

    /**
     * Updates in-memory session reference after profile modifications.
     */
    public void refreshSession(Student updated) {
        if (this.currentStudent != null && this.currentStudent.getUserId() == updated.getUserId()) {
            this.currentStudent = updated;
        }
    }
}
