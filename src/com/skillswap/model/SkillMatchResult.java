package com.skillswap.model;

import java.util.ArrayList;
import java.util.List;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Skill Matching Algorithm
 * Author: Priyanshi
 * Description: Encapsulates match result between two students.
 *              Implements Comparable<SkillMatchResult> to enable natural sorting in
 *              PriorityQueue and Collections.sort (descending match score).
 */
public class SkillMatchResult implements Comparable<SkillMatchResult> {

    private Student matchedStudent;
    private double matchScore;
    private List<String> complementarySkillsTheyTeach; // Skills they teach that you want to learn
    private List<String> complementarySkillsYouTeach;   // Skills you teach that they want to learn
    private boolean isMutualSwap;                      // True if 2-way bilateral swap possible
    private double compatibilityPercentage;            // 0% to 100% compatibility score
    private double trustScore;                         // Peer's reliability & trust score (0-100)
    private String trustBadge;                         // Peer's trust badge
    private int availabilityOverlapCount;              // Number of overlapping availability slots
    private String compatibilityBreakdown;             // Human-readable breakdown of score factors

    public SkillMatchResult(Student matchedStudent) {
        this.matchedStudent = matchedStudent;
        this.complementarySkillsTheyTeach = new ArrayList<>();
        this.complementarySkillsYouTeach = new ArrayList<>();
        this.matchScore = 0.0;
        this.isMutualSwap = false;
    }

    public Student getMatchedStudent() {
        return matchedStudent;
    }

    public double getMatchScore() {
        return matchScore;
    }

    public void setMatchScore(double matchScore) {
        this.matchScore = matchScore;
    }

    public List<String> getComplementarySkillsTheyTeach() {
        return complementarySkillsTheyTeach;
    }

    public List<String> getComplementarySkillsYouTeach() {
        return complementarySkillsYouTeach;
    }

    public boolean isMutualSwap() {
        return isMutualSwap;
    }

    public void setMutualSwap(boolean mutualSwap) {
        isMutualSwap = mutualSwap;
    }

    public double getCompatibilityPercentage() {
        return compatibilityPercentage;
    }

    public void setCompatibilityPercentage(double compatibilityPercentage) {
        this.compatibilityPercentage = compatibilityPercentage;
    }

    public double getTrustScore() {
        return trustScore;
    }

    public void setTrustScore(double trustScore) {
        this.trustScore = trustScore;
    }

    public String getTrustBadge() {
        return trustBadge != null ? trustBadge : "Rising Peer";
    }

    public void setTrustBadge(String trustBadge) {
        this.trustBadge = trustBadge;
    }

    public int getAvailabilityOverlapCount() {
        return availabilityOverlapCount;
    }

    public void setAvailabilityOverlapCount(int availabilityOverlapCount) {
        this.availabilityOverlapCount = availabilityOverlapCount;
    }

    public String getCompatibilityBreakdown() {
        return compatibilityBreakdown != null ? compatibilityBreakdown : "";
    }

    public void setCompatibilityBreakdown(String compatibilityBreakdown) {
        this.compatibilityBreakdown = compatibilityBreakdown;
    }

    /**
     * Natural ordering for PriorityQueue: highest match score first.
     */
    @Override
    public int compareTo(SkillMatchResult other) {
        return Double.compare(other.matchScore, this.matchScore);
    }

    @Override
    public String toString() {
        return String.format("%s (Score: %.1f | Mutual: %s)",
                matchedStudent.getFullName(), matchScore, isMutualSwap ? "YES" : "NO");
    }
}
