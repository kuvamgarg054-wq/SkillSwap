package com.skillswap.service;

import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import com.skillswap.dao.SkillDAO;
import com.skillswap.dao.impl.SkillDAOImpl;
import com.skillswap.exception.SkillNotFoundException;
import com.skillswap.exception.ValidationException;
import com.skillswap.model.Skill;
import com.skillswap.model.SkillLevel;
import com.skillswap.model.SkillType;
import com.skillswap.model.StudentSkill;
import com.skillswap.util.ValidationUtil;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Skill Management Service
 * Author: Priyanshi
 * Description: Manages master skills directory and student teaching/learning skill inventories.
 *              Demonstrates Collections: HashSet, LinkedHashSet, TreeSet, and custom Comparators.
 */
public class SkillService {

    private final SkillDAO skillDAO;

    public SkillService() {
        this.skillDAO = new SkillDAOImpl();
    }

    public SkillService(SkillDAO skillDAO) {
        this.skillDAO = skillDAO;
    }

    /**
     * Retrieves all master skills in sorted order by name (using TreeSet with Comparator).
     */
    public Set<Skill> getAllMasterSkillsSorted() {
        List<Skill> masterSkills = skillDAO.findAllMasterSkills();
        // TreeSet with custom Comparator sorting alphabetically by skill name
        Set<Skill> sortedSet = new TreeSet<>(Comparator.comparing(Skill::getSkillName, String.CASE_INSENSITIVE_ORDER));
        sortedSet.addAll(masterSkills);
        return sortedSet;
    }

    /**
     * Retrieves distinct categories of skills available using LinkedHashSet (preserving order).
     */
    public Set<String> getSkillCategories() {
        List<Skill> list = skillDAO.findAllMasterSkills();
        Set<String> categories = new LinkedHashSet<>();
        for (Skill s : list) {
            categories.add(s.getCategory());
        }
        return categories;
    }

    /**
     * Adds a new skill to the platform master catalog.
     */
    public Skill addMasterSkill(String name, String category, String description) throws ValidationException {
        ValidationUtil.requireNonEmpty(name, "Skill Name");
        ValidationUtil.requireNonEmpty(category, "Skill Category");

        Optional<Skill> existing = skillDAO.findSkillByName(name);
        if (existing.isPresent()) {
            throw new ValidationException("Skill '" + name + "' already exists in catalog.");
        }

        Skill skill = new Skill(0, name, category, description);
        int id = skillDAO.createMasterSkill(skill);
        skill.setSkillId(id);
        return skill;
    }

    /**
     * Adds a skill to student's TEACH or LEARN inventory.
     * Prevents duplicate assignments using HashSet logic.
     */
    public boolean addSkillToStudent(int studentId, int skillId, SkillType skillType,
                                     SkillLevel skillLevel, double yearsExperience)
            throws SkillNotFoundException, ValidationException {

        Optional<Skill> skillOpt = skillDAO.findSkillById(skillId);
        if (skillOpt.isEmpty()) {
            throw new SkillNotFoundException("Skill with ID " + skillId + " does not exist in master catalog.");
        }

        // Verify that student does not register the exact same skill as both TEACH and LEARN simultaneously
        SkillType oppositeType = (skillType == SkillType.TEACH) ? SkillType.LEARN : SkillType.TEACH;
        if (skillDAO.hasStudentSkill(studentId, skillId, oppositeType)) {
            throw new ValidationException("You cannot simultaneously offer to TEACH and request to LEARN the same skill ('"
                    + skillOpt.get().getSkillName() + "'). Please remove it first.");
        }

        StudentSkill studentSkill = new StudentSkill(0, studentId, skillOpt.get(), skillType, skillLevel, yearsExperience);
        return skillDAO.addStudentSkill(studentSkill);
    }

    /**
     * Removes a skill from student's TEACH or LEARN inventory.
     */
    public boolean removeSkillFromStudent(int studentId, int skillId, SkillType skillType) {
        return skillDAO.removeStudentSkill(studentId, skillId, skillType);
    }

    /**
     * Returns skills the student teaches.
     */
    public List<StudentSkill> getTeachingSkills(int studentId) {
        return skillDAO.findSkillsByStudentId(studentId, SkillType.TEACH);
    }

    /**
     * Returns skills the student wants to learn.
     */
    public List<StudentSkill> getLearningSkills(int studentId) {
        return skillDAO.findSkillsByStudentId(studentId, SkillType.LEARN);
    }

    /**
     * Finds skill by ID.
     */
    public Optional<Skill> getSkillById(int skillId) {
        return skillDAO.findSkillById(skillId);
    }
}
