package com.skillswap.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import com.skillswap.dao.SkillDAO;
import com.skillswap.exception.DatabaseException;
import com.skillswap.model.Skill;
import com.skillswap.model.SkillLevel;
import com.skillswap.model.SkillType;
import com.skillswap.model.StudentSkill;
import com.skillswap.model.VerificationStatus;
import com.skillswap.util.DBConnectionManager;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Skill Management DAO Implementation
 * Author: Priyanshi
 * Description: JDBC operations for master skills directory and student skill mappings.
 */
public class SkillDAOImpl implements SkillDAO {

    private final DBConnectionManager dbManager = DBConnectionManager.getInstance();

    @Override
    public int createMasterSkill(Skill skill) {
        String sql = "INSERT INTO skills (skill_name, category, description) VALUES (?, ?, ?)";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, skill.getSkillName());
            stmt.setString(2, skill.getCategory());
            stmt.setString(3, skill.getDescription());

            stmt.executeUpdate();
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    skill.setSkillId(id);
                    return id;
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error adding master skill: " + e.getMessage(), e);
        }
        return 0;
    }

    @Override
    public List<Skill> findAllMasterSkills() {
        List<Skill> list = new ArrayList<>();
        String sql = "SELECT skill_id, skill_name, category, description FROM skills ORDER BY category, skill_name";
        try (Connection conn = dbManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                list.add(new Skill(
                        rs.getInt("skill_id"),
                        rs.getString("skill_name"),
                        rs.getString("category"),
                        rs.getString("description")
                ));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving master skills: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public Optional<Skill> findSkillById(int skillId) {
        String sql = "SELECT skill_id, skill_name, category, description FROM skills WHERE skill_id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, skillId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new Skill(
                            rs.getInt("skill_id"),
                            rs.getString("skill_name"),
                            rs.getString("category"),
                            rs.getString("description")
                    ));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error finding skill by ID: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public Optional<Skill> findSkillByName(String skillName) {
        String sql = "SELECT skill_id, skill_name, category, description FROM skills WHERE LOWER(skill_name) = LOWER(?)";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, skillName);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new Skill(
                            rs.getInt("skill_id"),
                            rs.getString("skill_name"),
                            rs.getString("category"),
                            rs.getString("description")
                    ));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error finding skill by name: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public boolean addStudentSkill(StudentSkill studentSkill) {
        String sql = "INSERT INTO student_skills (student_id, skill_id, skill_type, skill_level, years_experience) " +
                     "VALUES (?, ?, ?, ?, ?) " +
                     "ON DUPLICATE KEY UPDATE skill_level = VALUES(skill_level), years_experience = VALUES(years_experience)";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, studentSkill.getStudentId());
            stmt.setInt(2, studentSkill.getSkill().getSkillId());
            stmt.setString(3, studentSkill.getSkillType().name());
            stmt.setString(4, studentSkill.getSkillLevel().name());
            stmt.setDouble(5, studentSkill.getYearsExperience());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error saving student skill: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean removeStudentSkill(int studentId, int skillId, SkillType skillType) {
        String sql = "DELETE FROM student_skills WHERE student_id = ? AND skill_id = ? AND skill_type = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, studentId);
            stmt.setInt(2, skillId);
            stmt.setString(3, skillType.name());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error deleting student skill: " + e.getMessage(), e);
        }
    }

    @Override
    public List<StudentSkill> findSkillsByStudentId(int studentId, SkillType skillType) {
        List<StudentSkill> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT ss.id, ss.student_id, ss.skill_type, ss.skill_level, ss.years_experience, ss.verification_status, " +
                "s.skill_id, s.skill_name, s.category, s.description " +
                "FROM student_skills ss INNER JOIN skills s ON ss.skill_id = s.skill_id " +
                "WHERE ss.student_id = ? "
        );
        if (skillType != null) {
            sql.append("AND ss.skill_type = ? ");
        }
        sql.append("ORDER BY s.skill_name ASC");

        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

            stmt.setInt(1, studentId);
            if (skillType != null) {
                stmt.setString(2, skillType.name());
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Skill skill = new Skill(
                            rs.getInt("skill_id"),
                            rs.getString("skill_name"),
                            rs.getString("category"),
                            rs.getString("description")
                    );
                    StudentSkill ss = new StudentSkill(
                            rs.getInt("id"),
                            rs.getInt("student_id"),
                            skill,
                            SkillType.valueOf(rs.getString("skill_type")),
                            SkillLevel.valueOf(rs.getString("skill_level")),
                            rs.getDouble("years_experience")
                    );
                    ss.setVerificationStatus(VerificationStatus.fromString(rs.getString("verification_status")));
                    list.add(ss);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving student skills: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public boolean hasStudentSkill(int studentId, int skillId, SkillType skillType) {
        String sql = "SELECT 1 FROM student_skills WHERE student_id = ? AND skill_id = ? AND skill_type = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, studentId);
            stmt.setInt(2, skillId);
            stmt.setString(3, skillType.name());

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error checking student skill duplicate: " + e.getMessage(), e);
        }
    }
}
