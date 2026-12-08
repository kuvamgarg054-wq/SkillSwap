package com.skillswap.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import com.skillswap.dao.SkillDAO;
import com.skillswap.dao.StudentProfileDAO;
import com.skillswap.dao.impl.SkillDAOImpl;
import com.skillswap.dao.impl.StudentProfileDAOImpl;
import com.skillswap.model.SkillType;
import com.skillswap.model.Student;
import com.skillswap.model.StudentSkill;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Student Search & Filtering
 * Author: Priyanshi
 * Description: Provides flexible search by student name, department, semester, and skill.
 *              Demonstrates:
 *              - Java Collections sorting with Collections.sort()
 *              - Multiple custom Comparator implementations (by name, department, semester)
 *              - Stream API operations: filter(), sorted(), map(), collect(Collectors.toList())
 */
public class StudentSearchService {

    private final StudentProfileDAO studentProfileDAO;
    private final SkillDAO skillDAO;

    public StudentSearchService() {
        this.studentProfileDAO = new StudentProfileDAOImpl();
        this.skillDAO = new SkillDAOImpl();
    }

    public StudentSearchService(StudentProfileDAO studentProfileDAO, SkillDAO skillDAO) {
        this.studentProfileDAO = studentProfileDAO;
        this.skillDAO = skillDAO;
    }

    /**
     * Loads all students with their teaching and learning skills populated.
     */
    public List<Student> loadAllStudentsWithSkills() {
        List<Student> students = studentProfileDAO.findAllStudents();
        for (Student s : students) {
            s.setTeachingSkills(skillDAO.findSkillsByStudentId(s.getUserId(), SkillType.TEACH));
            s.setLearningSkills(skillDAO.findSkillsByStudentId(s.getUserId(), SkillType.LEARN));
        }
        return students;
    }

    /**
     * Searches students by matching full name (case-insensitive substring) using Stream API.
     */
    public List<Student> searchByName(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return loadAllStudentsWithSkills();
        }
        String lowerKeyword = keyword.trim().toLowerCase();
        return loadAllStudentsWithSkills().stream()
                .filter(s -> s.getFullName().toLowerCase().contains(lowerKeyword) ||
                             s.getUsername().toLowerCase().contains(lowerKeyword))
                .collect(Collectors.toList());
    }

    /**
     * Filters students by academic department using Stream API.
     */
    public List<Student> filterByDepartment(String department) {
        if (department == null || department.trim().isEmpty()) {
            return loadAllStudentsWithSkills();
        }
        return loadAllStudentsWithSkills().stream()
                .filter(s -> s.getDepartment().equalsIgnoreCase(department.trim()))
                .collect(Collectors.toList());
    }

    /**
     * Filters students who TEACH a specific skill name.
     */
    public List<Student> filterBySkillTaught(String skillName) {
        if (skillName == null || skillName.trim().isEmpty()) {
            return loadAllStudentsWithSkills();
        }
        String target = skillName.trim().toLowerCase();
        return loadAllStudentsWithSkills().stream()
                .filter(s -> s.getTeachingSkills().stream()
                        .anyMatch(sk -> sk.getSkill().getSkillName().toLowerCase().contains(target)))
                .collect(Collectors.toList());
    }

    /**
     * Filters students who want to LEARN a specific skill name.
     */
    public List<Student> filterBySkillWanted(String skillName) {
        if (skillName == null || skillName.trim().isEmpty()) {
            return loadAllStudentsWithSkills();
        }
        String target = skillName.trim().toLowerCase();
        return loadAllStudentsWithSkills().stream()
                .filter(s -> s.getLearningSkills().stream()
                        .anyMatch(sk -> sk.getSkill().getSkillName().toLowerCase().contains(target)))
                .collect(Collectors.toList());
    }

    /**
     * Sorts student list by Full Name alphabetically using Comparator.
     */
    public void sortByName(List<Student> list, boolean ascending) {
        Comparator<Student> comparator = Comparator.comparing(Student::getFullName, String.CASE_INSENSITIVE_ORDER);
        if (!ascending) {
            comparator = comparator.reversed();
        }
        Collections.sort(list, comparator);
    }

    /**
     * Sorts student list by Semester using Comparator.
     */
    public void sortBySemester(List<Student> list, boolean ascending) {
        Comparator<Student> comparator = Comparator.comparingInt(Student::getSemester);
        if (!ascending) {
            comparator = comparator.reversed();
        }
        Collections.sort(list, comparator);
    }

    /**
     * Sorts student list by Department using Comparator.
     */
    public void sortByDepartment(List<Student> list) {
        Collections.sort(list, Comparator.comparing(Student::getDepartment, String.CASE_INSENSITIVE_ORDER));
    }
}
