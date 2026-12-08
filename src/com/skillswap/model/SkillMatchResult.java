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
