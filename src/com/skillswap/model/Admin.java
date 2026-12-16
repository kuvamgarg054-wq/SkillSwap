package com.skillswap.model;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Admin Management (OOP: Inheritance & Polymorphism)
 * Author: Kuvam
 * Description: Subclass representing a platform Administrator, inheriting from User.
 *              Demonstrates polymorphism via getDisplayRoleTitle() override.
 */
public class Admin extends User {

    private String adminLevel;

    public Admin() {
        super();
        setRole(UserRole.ADMIN);
        this.adminLevel = "SUPER_ADMIN";
    }

    public Admin(int userId, String username, String passwordHash, String fullName,
                 String email, String phone, String adminLevel) {
        super(userId, username, passwordHash, fullName, email, phone, UserRole.ADMIN);
        this.adminLevel = adminLevel != null ? adminLevel : "ADMIN";
    }

    @Override
    public String getDisplayRoleTitle() {
        return "Platform Administrator (" + adminLevel + ")";
    }

    public String getAdminLevel() {
        return adminLevel;
    }

    public void setAdminLevel(String adminLevel) {
        this.adminLevel = adminLevel;
    }

    @Override
    public String toString() {
        return String.format("Admin[id=%d, username='%s', name='%s', status=%s]",
                getUserId(), getUsername(), getFullName(), getAccountStatus());
    }
}
