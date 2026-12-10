package com.skillswap.service;

import java.util.Optional;
import com.skillswap.dao.StudentProfileDAO;
import com.skillswap.dao.impl.StudentProfileDAOImpl;
import com.skillswap.exception.ValidationException;
import com.skillswap.model.Student;
import com.skillswap.util.ValidationUtil;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Student Profiles Service
 * Author: Kuvam
 * Description: Manages student academic profile viewing and field updates
 *              (department, semester, bio, contact details) with comprehensive validation.
 */
public class StudentProfileService {

    private final StudentProfileDAO studentProfileDAO;

    public StudentProfileService() {
        this.studentProfileDAO = new StudentProfileDAOImpl();
    }

    public StudentProfileService(StudentProfileDAO studentProfileDAO) {
        this.studentProfileDAO = studentProfileDAO;
    }

    /**
     * Retrieves student profile by student ID.
     */
    public Optional<Student> getProfile(int studentId) {
        return studentProfileDAO.findById(studentId);
    }

    /**
     * Updates student profile fields with validation checks.
     */
    public boolean updateProfile(Student student, String fullName, String phone,
                                 String department, int semester, String bio) throws ValidationException {
        ValidationUtil.requireNonEmpty(fullName, "Full Name");
        ValidationUtil.validatePhone(phone);
        ValidationUtil.requireNonEmpty(department, "Department");
        ValidationUtil.validateSemester(semester);

        student.setFullName(fullName);
        student.setPhone(phone);
        student.setDepartment(department);
        student.setSemester(semester);
        student.setBio(bio);

        return studentProfileDAO.updateProfile(student);
    }
}
