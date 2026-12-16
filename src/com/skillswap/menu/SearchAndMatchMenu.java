package com.skillswap.menu;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import com.skillswap.model.SkillMatchResult;
import com.skillswap.model.Student;
import com.skillswap.model.StudentSkill;
import com.skillswap.service.AuthService;
import com.skillswap.service.SkillMatchingService;
import com.skillswap.service.StudentSearchService;
import com.skillswap.util.ConsoleFormatter;
import com.skillswap.util.InputReader;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Student Search & Skill Matchmaker Menu UI
 * Author: Priyanshi
 * Description: Console UI for searching students, sorting, filtering, and running
 *              the smart skill matching algorithm.
 */
public class SearchAndMatchMenu {

    private final AuthService authService;
    private final StudentSearchService searchService;
    private final SkillMatchingService matchingService;

    public SearchAndMatchMenu(AuthService authService,
                              StudentSearchService searchService,
                              SkillMatchingService matchingService) {
        this.authService = authService;
        this.searchService = searchService;
        this.matchingService = matchingService;
    }

    public void displayMenu() {
        boolean back = false;
        while (!back) {
            ConsoleFormatter.printSectionHeader("STUDENT SEARCH & SMART SKILL MATCHING");
            System.out.println("1. Find Smart Skill Matches (Automated Recommendation Algorithm)");
            System.out.println("2. Search Students by Name");
            System.out.println("3. Filter Students by Academic Department");
            System.out.println("4. Filter Students Who TEACH a Specific Skill");
            System.out.println("5. Filter Students Who Want to LEARN a Specific Skill");
            System.out.println("6. View All Students (with Sorting Options)");
            System.out.println("7. Back to Main Dashboard");
            ConsoleFormatter.printDivider();

            int choice = InputReader.readInt("Select option (1-7): ", 1, 7);
            switch (choice) {
                case 1 -> runSmartMatching();
                case 2 -> searchByName();
                case 3 -> filterByDept();
                case 4 -> filterBySkillTaught();
                case 5 -> filterBySkillLearned();
                case 6 -> viewAllWithSorting();
                case 7 -> back = true;
            }
        }
    }

    private void runSmartMatching() {
        Student current = authService.getCurrentStudent();
        ConsoleFormatter.printSectionHeader("SMART SKILL MATCHMAKER");
        System.out.println("Analyzing your teach/learn profile against all peers in the database...\n");

        List<SkillMatchResult> matches = matchingService.findMatches(current.getUserId());

        if (matches.isEmpty()) {
            ConsoleFormatter.printInfo("No compatible matches found yet. Tip: Add more skills to your TEACH and LEARN lists!");
            return;
        }

        ConsoleFormatter.printSuccess("Found " + matches.size() + " potential skill exchange matches!");

        // Table presentation of top matches with compatibility percentage & trust score
        String[] headers = {"Student Name", "Dept", "Compat %", "Trust Score", "Avail Overlap", "Mutual?", "They Teach (You Need)", "You Teach (They Need)"};
        List<String[]> rows = new ArrayList<>();
        for (SkillMatchResult r : matches) {
            Student s = r.getMatchedStudent();
            rows.add(new String[]{
                    s.getFullName(),
                    s.getDepartment(),
                    String.format("%.1f%%", r.getCompatibilityPercentage()),
                    String.format("%.1f%% (%s)", r.getTrustScore(), r.getTrustBadge()),
                    r.getAvailabilityOverlapCount() + " slot(s)",
                    r.isMutualSwap() ? "★ YES" : "No",
                    String.join(", ", r.getComplementarySkillsTheyTeach()),
                    String.join(", ", r.getComplementarySkillsYouTeach())
            });
        }
        ConsoleFormatter.printTable(headers, rows);

        System.out.println("\n--- Compatibility Breakdown ---");
        for (SkillMatchResult r : matches) {
            System.out.printf("• %-18s : %.1f%% -> %s%n",
                    r.getMatchedStudent().getFullName(), r.getCompatibilityPercentage(), r.getCompatibilityBreakdown());
        }

        // Grouping breakdown by score tiers
        System.out.println("\n--- Compatibility Tier Breakdown (TreeMap Analysis) ---");
        Map<String, List<SkillMatchResult>> tiers = matchingService.groupMatchesByScoreTier(matches);
        for (Map.Entry<String, List<SkillMatchResult>> entry : tiers.entrySet()) {
            System.out.printf("• %s: %d candidate(s)%n", entry.getKey(), entry.getValue().size());
        }
    }

    private void searchByName() {
        String keyword = InputReader.readString("Enter student name keyword to search: ");
        List<Student> results = searchService.searchByName(keyword);
        displayStudentList(results);
    }

    private void filterByDept() {
        String dept = InputReader.readString("Enter department name (e.g. Computer Science): ");
        List<Student> results = searchService.filterByDepartment(dept);
        displayStudentList(results);
    }

    private void filterBySkillTaught() {
        String skill = InputReader.readString("Enter skill name to search mentors for: ");
        List<Student> results = searchService.filterBySkillTaught(skill);
        displayStudentList(results);
    }

    private void filterBySkillLearned() {
        String skill = InputReader.readString("Enter skill name to find interested learners: ");
        List<Student> results = searchService.filterBySkillWanted(skill);
        displayStudentList(results);
    }

    private void viewAllWithSorting() {
        List<Student> list = searchService.loadAllStudentsWithSkills();
        System.out.println("\nChoose Sorting Order:");
        System.out.println("1. Sort by Full Name (A-Z)");
        System.out.println("2. Sort by Full Name (Z-A)");
        System.out.println("3. Sort by Semester (Ascending)");
        System.out.println("4. Sort by Semester (Descending)");
        System.out.println("5. Sort by Department");
        int opt = InputReader.readInt("Select sorting (1-5): ", 1, 5);

        switch (opt) {
            case 1 -> searchService.sortByName(list, true);
            case 2 -> searchService.sortByName(list, false);
            case 3 -> searchService.sortBySemester(list, true);
            case 4 -> searchService.sortBySemester(list, false);
            case 5 -> searchService.sortByDepartment(list);
        }

        displayStudentList(list);
    }

    private void displayStudentList(List<Student> students) {
        ConsoleFormatter.printSectionHeader("STUDENT DIRECTORY");
        String[] headers = {"ID", "Name", "Roll No", "Department", "Sem", "Teaches", "Wants to Learn"};
        List<String[]> rows = new ArrayList<>();

        for (Student s : students) {
            List<String> teachNames = s.getTeachingSkills().stream()
                    .map(ss -> ss.getSkill().getSkillName())
                    .toList();
            List<String> learnNames = s.getLearningSkills().stream()
                    .map(ss -> ss.getSkill().getSkillName())
                    .toList();

            rows.add(new String[]{
                    String.valueOf(s.getUserId()),
                    s.getFullName(),
                    s.getRollNumber(),
                    s.getDepartment(),
                    String.valueOf(s.getSemester()),
                    teachNames.isEmpty() ? "None" : String.join(", ", teachNames),
                    learnNames.isEmpty() ? "None" : String.join(", ", learnNames)
            });
        }
        ConsoleFormatter.printTable(headers, rows);
    }
}
