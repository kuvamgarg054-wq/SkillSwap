package com.skillswap.model;

import java.sql.Timestamp;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: User Base Abstraction (OOP: Abstraction & Encapsulation)
 * Author: Kuvam
 * Description: Abstract base class representing generic platform users.
 *              Demonstrates encapsulation (private fields, public getters/setters),
 *              abstract methods, constructor overloading, and toString() polymorphism.
 */
public abstract class User {

    private int userId;
    private String username;
    private String passwordHash;
    private String fullName;
    private String email;
    private String phone;
    private UserRole role;
    private Timestamp createdAt;

    // Default constructor
    public User() {
        this.role = UserRole.STUDENT;
    }

    // Parameterized constructor
    public User(int userId, String username, String passwordHash, String fullName, String email, String phone, UserRole role) {
        this.userId = userId;
        this.username = username;
        this.passwordHash = passwordHash;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.role = role != null ? role : UserRole.STUDENT;
    }

    // Abstract method demonstrating OOP abstraction
    public abstract String getDisplayRoleTitle();

    // Getters and Setters demonstrating encapsulation
    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public UserRole getRole() {
        return role;
    }

    public void setRole(UserRole role) {
        this.role = role;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return String.format("User[id=%d, username='%s', name='%s', email='%s', role=%s]",
                userId, username, fullName, email, role);
    }
}
