package com.skillswap.dao;

import java.util.List;
import java.util.Optional;
import com.skillswap.model.Skill;
import com.skillswap.model.StudentSkill;
import com.skillswap.model.SkillType;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Skill Management DAO Interface
 * Author: Priyanshi
 * Description: Data Access Object interface for master skills catalog and student teach/learn inventory.
 */
public interface SkillDAO {

    /**
     * Adds a new skill into the master directory.
     */
    int createMasterSkill(Skill skill);

    /**
     * Retrieves all master skills in catalog.
     */
    List<Skill> findAllMasterSkills();

    /**
     * Finds skill by id.
     */
    Optional<Skill> findSkillById(int skillId);

    /**
     * Finds skill by name.
     */
    Optional<Skill> findSkillByName(String skillName);

    /**
     * Adds or updates a student skill (TEACH or LEARN).
     */
    boolean addStudentSkill(StudentSkill studentSkill);

    /**
     * Removes a student skill by studentId, skillId, and skillType.
     */
    boolean removeStudentSkill(int studentId, int skillId, SkillType skillType);

    /**
     * Retrieves all skills offered or sought by a specific student.
     */
    List<StudentSkill> findSkillsByStudentId(int studentId, SkillType skillType);

    /**
     * Checks if student already registered this skill with specified type.
     */
    boolean hasStudentSkill(int studentId, int skillId, SkillType skillType);
}
