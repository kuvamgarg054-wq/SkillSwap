package com.skillswap.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.PriorityQueue;
import java.util.TreeMap;
import java.util.stream.Collectors;
import com.skillswap.dao.SkillDAO;
import com.skillswap.dao.StudentProfileDAO;
import com.skillswap.dao.impl.SkillDAOImpl;
import com.skillswap.dao.impl.StudentProfileDAOImpl;
import com.skillswap.model.MatchingPreference;
import com.skillswap.model.SkillMatchResult;
import com.skillswap.model.SkillType;
import com.skillswap.model.Student;
import com.skillswap.model.StudentSkill;
import com.skillswap.model.TrustScoreSummary;
import com.skillswap.model.VerificationStatus;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Enhanced Smart Skill Matching & Compatibility Score Engine
 * Author: Priyanshi
 * Description: Calculates percentage-based compatibility scores (0-100%) using:
 *              - Skill requirements & proficiency level alignment
 *              - Mutual 2-way skill exchange bonus
 *              - Verified teaching skill bonus
 *              - Student matching preferences (department & mode)
 *              - Overlapping weekly availability slots
 *              - Peer Reliability & Trust Scores
 */
public class SkillMatchingService {

    private final StudentProfileDAO studentProfileDAO;
    private final SkillDAO skillDAO;
    private final AvailabilityService availabilityService;
    private final TrustScoreService trustScoreService;

    public SkillMatchingService() {
        this.studentProfileDAO = new StudentProfileDAOImpl();
        this.skillDAO = new SkillDAOImpl();
        this.availabilityService = new AvailabilityService();
        this.trustScoreService = new TrustScoreService();
    }

    public SkillMatchingService(StudentProfileDAO studentProfileDAO, SkillDAO skillDAO) {
        this.studentProfileDAO = studentProfileDAO;
        this.skillDAO = skillDAO;
        this.availabilityService = new AvailabilityService();
        this.trustScoreService = new TrustScoreService();
    }

    /**
     * Calculates smart skill matches with percentage-based compatibility scores.
     */
    public List<SkillMatchResult> findMatches(int currentStudentId) {
        Optional<Student> meOpt = studentProfileDAO.findById(currentStudentId);
        String myDepartment = meOpt.map(Student::getDepartment).orElse("");
        MatchingPreference myPref = availabilityService.getMatchingPreferences(currentStudentId);

        List<StudentSkill> myTeachSkills = skillDAO.findSkillsByStudentId(currentStudentId, SkillType.TEACH);
        List<StudentSkill> myLearnSkills = skillDAO.findSkillsByStudentId(currentStudentId, SkillType.LEARN);

        Map<Integer, StudentSkill> myTeachMap = myTeachSkills.stream()
                .collect(Collectors.toMap(ss -> ss.getSkill().getSkillId(), ss -> ss, (a, b) -> a));
        Map<Integer, StudentSkill> myLearnMap = myLearnSkills.stream()
                .collect(Collectors.toMap(ss -> ss.getSkill().getSkillId(), ss -> ss, (a, b) -> a));

        PriorityQueue<SkillMatchResult> matchQueue = new PriorityQueue<>();
        List<Student> allStudents = studentProfileDAO.findAllStudents();

        for (Student peer : allStudents) {
            if (peer.getUserId() == currentStudentId) {
                continue;
            }

            List<StudentSkill> peerTeachSkills = skillDAO.findSkillsByStudentId(peer.getUserId(), SkillType.TEACH);
            List<StudentSkill> peerLearnSkills = skillDAO.findSkillsByStudentId(peer.getUserId(), SkillType.LEARN);
            peer.setTeachingSkills(peerTeachSkills);
            peer.setLearningSkills(peerLearnSkills);

            SkillMatchResult result = new SkillMatchResult(peer);
            double rawScore = 0.0;
            boolean hasVerifiedMatch = false;
            boolean meetsMinLevel = false;

            // 1. Direct Direction: Skills peer teaches that I want to learn
            for (StudentSkill pt : peerTeachSkills) {
                int skillId = pt.getSkill().getSkillId();
                if (myLearnMap.containsKey(skillId)) {
                    String verifiedTag = pt.getVerificationStatus() == VerificationStatus.VERIFIED ? " ✓" : "";
                    result.getComplementarySkillsTheyTeach().add(
                            pt.getSkill().getSkillName() + " (" + pt.getSkillLevel() + verifiedTag + ")");
                    rawScore += (pt.getSkillLevel().getWeight() * 10.0) + (pt.getYearsExperience() * 5.0);

                    if (pt.getVerificationStatus() == VerificationStatus.VERIFIED) {
                        hasVerifiedMatch = true;
                    }
                    if (pt.getSkillLevel().getWeight() >= myPref.getMinTeacherLevel().getWeight()) {
                        meetsMinLevel = true;
                    }
                }
            }

            // 2. Reverse Direction: Skills I teach that peer wants to learn
            for (StudentSkill pl : peerLearnSkills) {
                int skillId = pl.getSkill().getSkillId();
                if (myTeachMap.containsKey(skillId)) {
                    StudentSkill myTeach = myTeachMap.get(skillId);
                    result.getComplementarySkillsYouTeach().add(
                            myTeach.getSkill().getSkillName() + " (" + myTeach.getSkillLevel() + ")");
                    rawScore += (myTeach.getSkillLevel().getWeight() * 10.0) + (myTeach.getYearsExperience() * 5.0);
                }
            }

            boolean canLearnFromThem = !result.getComplementarySkillsTheyTeach().isEmpty();
            boolean canTeachThem = !result.getComplementarySkillsYouTeach().isEmpty();

            if (!canLearnFromThem && !canTeachThem) {
                continue; // Not a match
            }

            if (canLearnFromThem && canTeachThem) {
                result.setMutualSwap(true);
                rawScore += 50.0;
            }

            // --- Compute Percentage-Based Compatibility Score (0% - 100%) ---
            // Component A: Skill Alignment & Proficiency (max 45%)
            double skillComponent = 0.0;
            if (canLearnFromThem) {
                skillComponent += meetsMinLevel ? 25.0 : 16.0;
            }
            if (canTeachThem) {
                skillComponent += 20.0;
            }

            // Component B: Mutual Swap Bonus (max 20%)
            double mutualComponent = result.isMutualSwap() ? 20.0 : 5.0;

            // Component C: Verified Skill Bonus (max 10%)
            double verificationComponent = hasVerifiedMatch ? 10.0 : 3.0;

            // Component D: Availability Overlap & Preferences (max 15%)
            int overlappingSlots = availabilityService.countOverlappingSlots(currentStudentId, peer.getUserId());
            result.setAvailabilityOverlapCount(overlappingSlots);
            double availabilityScore = Math.min(10.0, overlappingSlots * 5.0);

            double prefScore = 2.0; // Base compatibility
            if (!myPref.isPreferSameDepartment() || peer.getDepartment().equalsIgnoreCase(myDepartment)) {
                prefScore += 3.0;
            }

            // Component E: Peer Trust Score (max 10%)
            TrustScoreSummary trustSummary = trustScoreService.getStudentTrustScore(peer.getUserId());
            result.setTrustScore(trustSummary.getTrustScore());
            result.setTrustBadge(trustSummary.getTrustBadge());
            double trustComponent = (trustSummary.getTrustScore() / 100.0) * 10.0;

            double compatibilityPct = Math.min(100.0,
                    skillComponent + mutualComponent + verificationComponent + availabilityScore + prefScore + trustComponent);

            result.setMatchScore(rawScore);
            result.setCompatibilityPercentage(Math.round(compatibilityPct * 10.0) / 10.0);
            result.setCompatibilityBreakdown(String.format(
                    "Skills:%.0f%% | Mutual:%.0f%% | Verified:%.0f%% | Avail/Pref:%.0f%% | Trust:%.1f%%",
                    skillComponent, mutualComponent, verificationComponent,
                    availabilityScore + prefScore, trustComponent));

            matchQueue.offer(result);
        }

        List<SkillMatchResult> sortedMatches = new ArrayList<>();
        while (!matchQueue.isEmpty()) {
            sortedMatches.add(matchQueue.poll());
        }

        // Re-sort descending by compatibilityPercentage (and matchScore as tie-breaker)
        sortedMatches.sort((a, b) -> {
            int cmp = Double.compare(b.getCompatibilityPercentage(), a.getCompatibilityPercentage());
            return cmp != 0 ? cmp : Double.compare(b.getMatchScore(), a.getMatchScore());
        });

        return sortedMatches;
    }

    /**
     * Groups match results by compatibility percentage tiers into a sorted TreeMap.
     */
    public Map<String, List<SkillMatchResult>> groupMatchesByScoreTier(List<SkillMatchResult> matches) {
        Map<String, List<SkillMatchResult>> tiers = new TreeMap<>(Collections.reverseOrder());
        tiers.put("1. Excellent Match (Compatibility >= 75%)", new ArrayList<>());
        tiers.put("2. Great Match (Compatibility 50% - 74%)", new ArrayList<>());
        tiers.put("3. Potential Match (Compatibility < 50%)", new ArrayList<>());

        for (SkillMatchResult r : matches) {
            if (r.getCompatibilityPercentage() >= 75.0) {
                tiers.get("1. Excellent Match (Compatibility >= 75%)").add(r);
            } else if (r.getCompatibilityPercentage() >= 50.0) {
                tiers.get("2. Great Match (Compatibility 50% - 74%)").add(r);
            } else {
                tiers.get("3. Potential Match (Compatibility < 50%)").add(r);
            }
        }

        return tiers;
    }
}
