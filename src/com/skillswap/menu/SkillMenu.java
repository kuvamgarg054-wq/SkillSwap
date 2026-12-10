package com.skillswap.menu;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import com.skillswap.exception.SkillNotFoundException;
import com.skillswap.exception.ValidationException;
import com.skillswap.model.Skill;
import com.skillswap.model.SkillLevel;
import com.skillswap.model.SkillType;
import com.skillswap.model.Student;
import com.skillswap.model.StudentSkill;
import com.skillswap.service.AuthService;
import com.skillswap.service.SkillService;
import com.skillswap.util.ConsoleFormatter;
import com.skillswap.util.InputReader;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Skill Management Menu UI
 * Author: Priyanshi
 * Description: Console UI allowing students to manage skills they teach or want to learn,
 *              view the master catalog, and add new skills.
 */
public class SkillMenu {

    private final AuthService authService;
    private final SkillService skillService;

    public SkillMenu(AuthService authService, SkillService skillService) {
        this.authService = authService;
        this.skillService = skillService;
    }

    public void displayMenu() {
        boolean back = false;
        while (!back) {
            ConsoleFormatter.printSectionHeader("SKILL INVENTORY MANAGEMENT");
            System.out.println("1. View My Teaching & Learning Skills");
            System.out.println("2. Add Skill I Can TEACH");
            System.out.println("3. Add Skill I Want to LEARN");
            System.out.println("4. Remove a Skill from My Profile");
            System.out.println("5. Browse Master Skills Catalog");
            System.out.println("6. Propose & Register a New Master Skill");
            System.out.println("7. Back to Main Dashboard");
            ConsoleFormatter.printDivider();

            int choice = InputReader.readInt("Select option (1-7): ", 1, 7);
            switch (choice) {
                case 1 -> viewMySkills();
                case 2 -> addSkill(SkillType.TEACH);
                case 3 -> addSkill(SkillType.LEARN);
                case 4 -> removeSkill();
                case 5 -> browseCatalog();
                case 6 -> registerNewSkill();
                case 7 -> back = true;
            }
        }
    }

    private void viewMySkills() {
        Student current = authService.getCurrentStudent();
        List<StudentSkill> teachList = skillService.getTeachingSkills(current.getUserId());
        List<StudentSkill> learnList = skillService.getLearningSkills(current.getUserId());

        ConsoleFormatter.printSectionHeader("SKILLS I CAN TEACH (Mentoring Offered)");
        String[] headers = {"ID", "Skill Name", "Category", "Proficiency Level", "Experience (Yrs)"};
        List<String[]> teachRows = new ArrayList<>();
        for (StudentSkill ss : teachList) {
            teachRows.add(new String[]{
                    String.valueOf(ss.getSkill().getSkillId()),
                    ss.getSkill().getSkillName(),
                    ss.getSkill().getCategory(),
                    ss.getSkillLevel().getDescription(),
                    String.format("%.1f", ss.getYearsExperience())
            });
        }
        ConsoleFormatter.printTable(headers, teachRows);

        ConsoleFormatter.printSectionHeader("SKILLS I WANT TO LEARN (Knowledge Sought)");
        List<String[]> learnRows = new ArrayList<>();
        for (StudentSkill ss : learnList) {
            learnRows.add(new String[]{
                    String.valueOf(ss.getSkill().getSkillId()),
                    ss.getSkill().getSkillName(),
                    ss.getSkill().getCategory(),
                    ss.getSkillLevel().getDescription(),
                    String.format("%.1f", ss.getYearsExperience())
            });
        }
        ConsoleFormatter.printTable(headers, learnRows);
    }

    private void addSkill(SkillType type) {
        Student current = authService.getCurrentStudent();
        browseCatalog();

        int skillId = InputReader.readInt("Enter Skill ID to add to your " + type + " list: ", 1, 1000);
        Optional<Skill> skillOpt = skillService.getSkillById(skillId);
        if (skillOpt.isEmpty()) {
            ConsoleFormatter.printError("Invalid Skill ID. Please choose from catalog.");
            return;
        }

        System.out.println("\nSelect Proficiency Level:");
        System.out.println("1. BEGINNER (Fundamentals / Novice)");
        System.out.println("2. INTERMEDIATE (Practical competence)");
        System.out.println("3. ADVANCED (Proficient / Project ready)");
        System.out.println("4. EXPERT (In-depth mastery / Teaching ready)");
        int levelChoice = InputReader.readInt("Select level (1-4): ", 1, 4);
        SkillLevel level = switch (levelChoice) {
            case 1 -> SkillLevel.BEGINNER;
            case 2 -> SkillLevel.INTERMEDIATE;
            case 3 -> SkillLevel.ADVANCED;
            default -> SkillLevel.EXPERT;
        };

        double years = (type == SkillType.TEACH)
                ? InputReader.readDouble("Years of experience with this skill (e.g., 1.5): ", 0.0, 30.0)
                : 0.0;

        try {
            boolean success = skillService.addSkillToStudent(current.getUserId(), skillId, type, level, years);
            if (success) {
                ConsoleFormatter.printSuccess("Skill '" + skillOpt.get().getSkillName() + "' added to your " + type + " inventory!");
            }
        } catch (SkillNotFoundException | ValidationException e) {
            ConsoleFormatter.printError(e.getMessage());
        }
    }

    private void removeSkill() {
        Student current = authService.getCurrentStudent();
        viewMySkills();

        System.out.println("Which inventory do you want to remove from?");
        System.out.println("1. TEACH Inventory");
        System.out.println("2. LEARN Inventory");
        int typeChoice = InputReader.readInt("Select (1-2): ", 1, 2);
        SkillType type = (typeChoice == 1) ? SkillType.TEACH : SkillType.LEARN;

        int skillId = InputReader.readInt("Enter Skill ID to remove: ", 1, 1000);
        boolean removed = skillService.removeSkillFromStudent(current.getUserId(), skillId, type);
        if (removed) {
            ConsoleFormatter.printSuccess("Skill successfully removed from your " + type + " list.");
        } else {
            ConsoleFormatter.printError("Skill ID " + skillId + " was not found in your " + type + " inventory.");
        }
    }

    private void browseCatalog() {
        Set<Skill> catalog = skillService.getAllMasterSkillsSorted();
        ConsoleFormatter.printSectionHeader("MASTER SKILLS CATALOG");
        String[] headers = {"Skill ID", "Skill Name", "Category", "Description"};
        List<String[]> rows = new ArrayList<>();
        for (Skill s : catalog) {
            rows.add(new String[]{
                    String.valueOf(s.getSkillId()),
                    s.getSkillName(),
                    s.getCategory(),
                    s.getDescription()
            });
        }
        ConsoleFormatter.printTable(headers, rows);
    }

    private void registerNewSkill() {
        ConsoleFormatter.printSectionHeader("REGISTER NEW MASTER SKILL");
        try {
            String name = InputReader.readString("Enter Skill Name (e.g., Rust Programming): ");
            String category = InputReader.readString("Enter Category (e.g., Systems Programming): ");
            String desc = InputReader.readString("Enter Brief Description: ");

            Skill created = skillService.addMasterSkill(name, category, desc);
            ConsoleFormatter.printSuccess("Skill '" + created.getSkillName() + "' registered in master catalog with ID: " + created.getSkillId());
        } catch (ValidationException e) {
            ConsoleFormatter.printError(e.getMessage());
        }
    }
}
