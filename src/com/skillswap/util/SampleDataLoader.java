package com.skillswap.util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Sample Data Populator Utility
 * Author: Purva & Kuvam
 * Description: Programmatically initializes database sample records if empty,
 *              enabling immediate viva demonstration without manual SQL imports.
 */
public class SampleDataLoader {

    private SampleDataLoader() {}

    /**
     * Checks if users table is populated; if empty, populates demo records.
     */
    public static void initializeSampleDataIfEmpty() {
        DBConnectionManager dbManager = DBConnectionManager.getInstance();
        try (Connection conn = dbManager.getConnection();
             Statement stmt = conn.createStatement()) {

            try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM users")) {
                if (rs.next() && rs.getInt(1) > 0) {
                    return; // Already populated
                }
            }

            ConsoleFormatter.printInfo("Database appears empty. Seeding initial demo sample data...");

            // Insert sample users
            String insertUser = "INSERT INTO users (user_id, username, password_hash, full_name, email, phone, role) VALUES (?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement uStmt = conn.prepareStatement(insertUser)) {
                insertUserRow(uStmt, 1, "kuvam_g", "Pass@123", "Kuvam Gupta", "kuvam@skillswap.edu", "9876543210");
                insertUserRow(uStmt, 2, "priyanshi_s", "Pass@123", "Priyanshi Sharma", "priyanshi@skillswap.edu", "9876543211");
                insertUserRow(uStmt, 3, "khushi_v", "Pass@123", "Khushi Verma", "khushi@skillswap.edu", "9876543212");
                insertUserRow(uStmt, 4, "purva_m", "Pass@123", "Purva Mishra", "purva@skillswap.edu", "9876543213");
            }

            // Insert student academic profiles
            String insertStudent = "INSERT INTO students (student_id, roll_number, department, semester, bio) VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement sStmt = conn.prepareStatement(insertStudent)) {
                insertStudentRow(sStmt, 1, "21BCSE101", "Computer Science", 5, "Enthusiastic backend engineer passionate about Java.");
                insertStudentRow(sStmt, 2, "21BCSE102", "Computer Science", 5, "Data science researcher focusing on Python ML.");
                insertStudentRow(sStmt, 3, "22BIT201", "Information Technology", 4, "Full-stack web developer and SQL enthusiast.");
                insertStudentRow(sStmt, 4, "22BIT202", "Information Technology", 4, "UI/UX designer and technical documentation writer.");
            }

            // Insert skills
            String insertSkill = "INSERT INTO skills (skill_id, skill_name, category, description) VALUES (?, ?, ?, ?)";
            try (PreparedStatement skStmt = conn.prepareStatement(insertSkill)) {
                insertSkillRow(skStmt, 1, "Java Programming", "Programming", "Core Java, OOP, Collections, and JDBC.");
                insertSkillRow(skStmt, 2, "Python Programming", "Programming", "Python fundamentals and libraries.");
                insertSkillRow(skStmt, 3, "Data Structures & Algorithms", "Computer Science", "Trees, Graphs, Sorting, Dynamic Programming.");
                insertSkillRow(skStmt, 4, "Database Management (SQL)", "Databases", "Relational modeling and complex queries.");
                insertSkillRow(skStmt, 5, "UI/UX Design", "Design", "Figma wireframing and user flows.");
                insertSkillRow(skStmt, 6, "Machine Learning", "Artificial Intelligence", "Supervised learning and models.");
            }

            // Insert student skills
            String insertSS = "INSERT INTO student_skills (student_id, skill_id, skill_type, skill_level, years_experience) VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement ssStmt = conn.prepareStatement(insertSS)) {
                insertSSRow(ssStmt, 1, 1, "TEACH", "EXPERT", 2.5);
                insertSSRow(ssStmt, 1, 5, "LEARN", "BEGINNER", 0.0);
                insertSSRow(ssStmt, 2, 6, "TEACH", "ADVANCED", 2.0);
                insertSSRow(ssStmt, 2, 1, "LEARN", "INTERMEDIATE", 0.5);
                insertSSRow(ssStmt, 3, 4, "TEACH", "ADVANCED", 2.0);
                insertSSRow(ssStmt, 3, 3, "LEARN", "BEGINNER", 0.0);
                insertSSRow(ssStmt, 4, 5, "TEACH", "INTERMEDIATE", 1.5);
                insertSSRow(ssStmt, 4, 4, "LEARN", "BEGINNER", 0.0);
            }

            ConsoleFormatter.printSuccess("Sample data successfully loaded into MySQL!");
        } catch (Exception e) {
            // Non-fatal if schema already contains data
        }
    }

    private static void insertUserRow(PreparedStatement stmt, int id, String user, String pass, String name, String email, String phone) throws Exception {
        stmt.setInt(1, id);
        stmt.setString(2, user);
        stmt.setString(3, pass);
        stmt.setString(4, name);
        stmt.setString(5, email);
        stmt.setString(6, phone);
        stmt.setString(7, "STUDENT");
        stmt.executeUpdate();
    }

    private static void insertStudentRow(PreparedStatement stmt, int id, String roll, String dept, int sem, String bio) throws Exception {
        stmt.setInt(1, id);
        stmt.setString(2, roll);
        stmt.setString(3, dept);
        stmt.setInt(4, sem);
        stmt.setString(5, bio);
        stmt.executeUpdate();
    }

    private static void insertSkillRow(PreparedStatement stmt, int id, String name, String cat, String desc) throws Exception {
        stmt.setInt(1, id);
        stmt.setString(2, name);
        stmt.setString(3, cat);
        stmt.setString(4, desc);
        stmt.executeUpdate();
    }

    private static void insertSSRow(PreparedStatement stmt, int sId, int skId, String type, String level, double exp) throws Exception {
        stmt.setInt(1, sId);
        stmt.setInt(2, skId);
        stmt.setString(3, type);
        stmt.setString(4, level);
        stmt.setDouble(5, exp);
        stmt.executeUpdate();
    }
}
