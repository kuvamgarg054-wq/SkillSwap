package com.skillswap.dao;

import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;
import com.skillswap.model.MatchingPreference;
import com.skillswap.model.StudentAvailability;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Student Availability & Matching Preferences DAO
 * Author: Priyanshi
 * Description: Data Access Object interface for managing weekly availability slots,
 *              session conflict detection, and matching preferences.
 */
public interface AvailabilityDAO {

    /**
     * Adds a weekly availability slot for a student.
     */
    int addAvailabilitySlot(StudentAvailability slot);

    /**
     * Removes an availability slot owned by a student.
     */
    boolean removeAvailabilitySlot(int availabilityId, int studentId);

    /**
     * Retrieves all active weekly availability slots for a student.
     */
    List<StudentAvailability> findAvailabilityByStudent(int studentId);

    /**
     * Checks if a student has an existing scheduled 1-on-1 study session overlapping the time window.
     */
    boolean hasOverlappingSession(int studentId, Timestamp startTime, int durationMinutes);

    /**
     * Saves or updates a student's matching preferences.
     */
    boolean saveMatchingPreference(MatchingPreference preference);

    /**
     * Retrieves a student's matching preferences.
     */
    Optional<MatchingPreference> findPreferenceByStudent(int studentId);
}
