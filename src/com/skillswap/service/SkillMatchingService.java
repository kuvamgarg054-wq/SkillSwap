package com.skillswap.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;
import com.skillswap.dao.SkillDAO;
import com.skillswap.dao.StudentProfileDAO;
import com.skillswap.dao.impl.SkillDAOImpl;
import com.skillswap.dao.impl.StudentProfileDAOImpl;
import com.skillswap.model.SkillMatchResult;
import com.skillswap.model.SkillType;
import com.skillswap.model.Student;
import com.skillswap.model.StudentSkill;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Skill Matching Algorithm
 * Author: Priyanshi
 * Description: Smart recommendation engine identifying students with compatible teaching/learning
 *              interests and calculating weighted match scores.
 *              Demonstrates:
 *              - PriorityQueue for natural ranking of highest compatibility scores
 *              - TreeMap for grouping match candidates into score brackets
 *              - Set intersections for bilateral exchange matching
 *              - Stream API for collection transformations
 */
public class SkillMatchingService {

    private final StudentProfileDAO studentProfileDAO;
    private final SkillDAO skillDAO;

    public SkillMatchingService() {
        this.studentProfileDAO = new StudentProfileDAOImpl();
        this.skillDAO = new SkillDAOImpl();
    }

    public SkillMatchingService(StudentProfileDAO studentProfileDAO, SkillDAO skillDAO) {
        this.studentProfileDAO = studentProfileDAO;
        this.skillDAO = skillDAO;
    }

    /**
     * Calculates smart skill matches for the target student against all other platform peers.
     * Uses PriorityQueue<SkillMatchResult> to order results by descending score.
     */
    public List<SkillMatchResult> findMatches(int currentStudentId) {
        // Load current student's skills
        List<StudentSkill> myTeachSkills = skillDAO.findSkillsByStudentId(currentStudentId, SkillType.TEACH);
        List<StudentSkill> myLearnSkills = skillDAO.findSkillsByStudentId(currentStudentId, SkillType.LEARN);

        // Sets of skill IDs for quick lookup
        Map<Integer, StudentSkill> myTeachMap = myTeachSkills.stream()
                .collect(Collectors.toMap(ss -> ss.getSkill().getSkillId(), ss -> ss));
        Map<Integer, StudentSkill> myLearnMap = myLearnSkills.stream()
                .collect(Collectors.toMap(ss -> ss.getSkill().getSkillId(), ss -> ss));

        // PriorityQueue ordered by natural compareTo (highest match score first)
        PriorityQueue<SkillMatchResult> matchQueue = new PriorityQueue<>();

        // Retrieve all other students
        List<Student> allStudents = studentProfileDAO.findAllStudents();

        for (Student peer : allStudents) {
            if (peer.getUserId() == currentStudentId) {
                continue; // Do not match with self
            }

            List<StudentSkill> peerTeachSkills = skillDAO.findSkillsByStudentId(peer.getUserId(), SkillType.TEACH);
            List<StudentSkill> peerLearnSkills = skillDAO.findSkillsByStudentId(peer.getUserId(), SkillType.LEARN);
            peer.setTeachingSkills(peerTeachSkills);
            peer.setLearningSkills(peerLearnSkills);

            SkillMatchResult result = new SkillMatchResult(peer);
            double score = 0.0;

            // 1. Direct Direction: Skills peer teaches that I want to learn
            for (StudentSkill pt : peerTeachSkills) {
                int skillId = pt.getSkill().getSkillId();
                if (myLearnMap.containsKey(skillId)) {
                    // Match found!
                    result.getComplementarySkillsTheyTeach().add(pt.getSkill().getSkillName() + " (" + pt.getSkillLevel() + ")");
                    // Weight score: proficiency level weight * 10 + years of experience * 5
                    score += (pt.getSkillLevel().getWeight() * 10.0) + (pt.getYearsExperience() * 5.0);
                }
            }

            // 2. Reverse Direction: Skills I teach that peer wants to learn
            for (StudentSkill pl : peerLearnSkills) {
                int skillId = pl.getSkill().getSkillId();
                if (myTeachMap.containsKey(skillId)) {
                    StudentSkill myTeach = myTeachMap.get(skillId);
                    result.getComplementarySkillsYouTeach().add(myTeach.getSkill().getSkillName() + " (" + myTeach.getSkillLevel() + ")");
                    score += (myTeach.getSkillLevel().getWeight() * 10.0) + (myTeach.getYearsExperience() * 5.0);
                }
            }

            // 3. Bilateral Mutual Skill Swap Bonus: Both teach what each other wants
            boolean canLearnFromThem = !result.getComplementarySkillsTheyTeach().isEmpty();
            boolean canTeachThem = !result.getComplementarySkillsYouTeach().isEmpty();

            if (canLearnFromThem && canTeachThem) {
                result.setMutualSwap(true);
                score += 50.0; // High bonus for perfect mutual skill exchange opportunity!
            }

            result.setMatchScore(score);

            // Only add to candidates if there is at least one complementary skill
            if (score > 0.0) {
                matchQueue.offer(result);
            }
        }

        // Drain PriorityQueue into sorted List
        List<SkillMatchResult> sortedMatches = new ArrayList<>();
        while (!matchQueue.isEmpty()) {
            sortedMatches.add(matchQueue.poll());
        }

        return sortedMatches;
    }

    /**
     * Groups match results by score ranges into a sorted TreeMap (Syllabus Lecture 11).
     */
    public Map<String, List<SkillMatchResult>> groupMatchesByScoreTier(List<SkillMatchResult> matches) {
        // TreeMap maintaining ordered tier categories
        Map<String, List<SkillMatchResult>> tiers = new TreeMap<>(Collections.reverseOrder());
        tiers.put("1. Excellent Match (Score >= 70)", new ArrayList<>());
        tiers.put("2. Great Match (Score 40 - 69)", new ArrayList<>());
        tiers.put("3. Potential Match (Score < 40)", new ArrayList<>());

        for (SkillMatchResult r : matches) {
            if (r.getMatchScore() >= 70.0) {
                tiers.get("1. Excellent Match (Score >= 70)").add(r);
            } else if (r.getMatchScore() >= 40.0) {
                tiers.get("2. Great Match (Score 40 - 69)").add(r);
            } else {
                tiers.get("3. Potential Match (Score < 40)").add(r);
            }
        }

        return tiers;
    }
}
