package com.skillswap.dao;

import java.util.List;
import java.util.Optional;
import com.skillswap.model.Student;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Student Profile Management DAO Interface
 * Author: Kuvam
 * Description: Data Access Object interface for querying and updating student profiles.
 */
public interface StudentProfileDAO {

    /**
     * Saves a student profile linked to a created user account.
     */
    boolean createStudentProfile(Student student);

    /**
     * Retrieves full student profile by studentId.
     */
    Optional<Student> findById(int studentId);

    /**
     * Retrieves student profile by student roll number.
     */
    Optional<Student> findByRollNumber(String rollNumber);

    /**
     * Updates student profile fields (department, semester, bio, phone, fullName).
     */
    boolean updateProfile(Student student);

    /**
     * Checks if roll number is already assigned.
     */
    boolean existsByRollNumber(String rollNumber);

    /**
     * Retrieves all student profiles in the system.
     */
    List<Student> findAllStudents();
}
