package com.skillswap.service;

import java.sql.Time;
import java.sql.Timestamp;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import com.skillswap.dao.AvailabilityDAO;
import com.skillswap.dao.impl.AvailabilityDAOImpl;
import com.skillswap.exception.AvailabilityConflictException;
import com.skillswap.exception.ValidationException;
import com.skillswap.model.MatchingPreference;
import com.skillswap.model.SkillLevel;
import com.skillswap.model.StudentAvailability;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Student Availability & Scheduling Conflict Detection Service
 * Author: Priyanshi
 * Description: Manages student weekly availability time slots, matching preferences,
 *              and detects overlapping scheduling conflicts against study sessions.
 */
public class AvailabilityService {

    private static final Set<String> VALID_DAYS = new HashSet<>(Arrays.asList(
            "MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY", "SUNDAY"));
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    private final AvailabilityDAO availabilityDAO;

    public AvailabilityService() {
        this.availabilityDAO = new AvailabilityDAOImpl();
    }

    public AvailabilityService(AvailabilityDAO availabilityDAO) {
        this.availabilityDAO = availabilityDAO;
    }

    /**
     * Adds a weekly recurring availability slot after checking format and overlap conflicts.
     */
    public StudentAvailability addAvailabilitySlot(int studentId, String dayOfWeek,
                                                   String startTimeStr, String endTimeStr, String mode)
            throws ValidationException, AvailabilityConflictException {

        if (dayOfWeek == null || !VALID_DAYS.contains(dayOfWeek.trim().toUpperCase())) {
            throw new ValidationException("Invalid day of week. Use MONDAY through SUNDAY.");
        }
        String normalizedDay = dayOfWeek.trim().toUpperCase();

        LocalTime startLocal;
        LocalTime endLocal;
        try {
            startLocal = LocalTime.parse(startTimeStr.trim(), TIME_FORMATTER);
            endLocal = LocalTime.parse(endTimeStr.trim(), TIME_FORMATTER);
        } catch (DateTimeParseException e) {
            throw new ValidationException("Invalid time format. Please use 24-hour HH:mm (e.g., 16:00).");
        }

        if (!endLocal.isAfter(startLocal)) {
            throw new ValidationException("End time must be strictly after start time.");
        }

        String normalizedMode = normalizeMode(mode);
        Time startSql = Time.valueOf(startLocal);
        Time endSql = Time.valueOf(endLocal);

        // Check overlap with existing weekly slots on the same day
        List<StudentAvailability> existing = availabilityDAO.findAvailabilityByStudent(studentId);
        for (StudentAvailability slot : existing) {
            if (slot.getDayOfWeek().equalsIgnoreCase(normalizedDay)) {
                boolean overlaps = startSql.before(slot.getEndTime()) && endSql.after(slot.getStartTime());
                if (overlaps) {
                    throw new AvailabilityConflictException(
                            "New slot overlaps with existing slot on " + normalizedDay +
                            " (" + slot.getStartTime() + " - " + slot.getEndTime() + ").");
                }
            }
        }

        StudentAvailability newSlot = new StudentAvailability(0, studentId, normalizedDay, startSql, endSql, normalizedMode, true);
        int id = availabilityDAO.addAvailabilitySlot(newSlot);
        newSlot.setAvailabilityId(id);
        return newSlot;
    }

    /**
     * Removes an availability slot owned by the student.
     */
    public boolean removeAvailabilitySlot(int availabilityId, int studentId) {
        return availabilityDAO.removeAvailabilitySlot(availabilityId, studentId);
    }

    /**
     * Returns all weekly availability slots for a student.
     */
    public List<StudentAvailability> getWeeklyAvailability(int studentId) {
        return availabilityDAO.findAvailabilityByStudent(studentId);
    }

    /**
     * Checks if a student has any scheduled study session conflicting with the proposed time window.
     */
    public void checkSessionConflict(int studentId, Timestamp scheduledTime, int durationMinutes)
            throws AvailabilityConflictException {
        if (availabilityDAO.hasOverlappingSession(studentId, scheduledTime, durationMinutes)) {
            throw new AvailabilityConflictException(
                    "Scheduling conflict detected for Student #" + studentId +
                    " around " + scheduledTime + " (" + durationMinutes + " mins).");
        }
    }

    /**
     * Counts how many weekly availability slots overlap between two students.
     */
    public int countOverlappingSlots(int studentAId, int studentBId) {
        List<StudentAvailability> slotsA = availabilityDAO.findAvailabilityByStudent(studentAId);
        List<StudentAvailability> slotsB = availabilityDAO.findAvailabilityByStudent(studentBId);

        int overlapCount = 0;
        for (StudentAvailability a : slotsA) {
            for (StudentAvailability b : slotsB) {
                if (a.getDayOfWeek().equalsIgnoreCase(b.getDayOfWeek())) {
                    boolean overlaps = a.getStartTime().before(b.getEndTime())
                            && a.getEndTime().after(b.getStartTime());
                    if (overlaps) {
                        overlapCount++;
                    }
                }
            }
        }
        return overlapCount;
    }

    /**
     * Saves or updates student matching preferences.
     */
    public boolean saveMatchingPreferences(int studentId, String preferredMode,
                                           boolean preferSameDepartment, SkillLevel minLevel) {
        MatchingPreference pref = new MatchingPreference(
                studentId, normalizeMode(preferredMode), preferSameDepartment, minLevel);
        return availabilityDAO.saveMatchingPreference(pref);
    }

    /**
     * Retrieves student matching preferences (or sensible defaults).
     */
    public MatchingPreference getMatchingPreferences(int studentId) {
        Optional<MatchingPreference> opt = availabilityDAO.findPreferenceByStudent(studentId);
        return opt.orElse(new MatchingPreference(studentId, "ANY", false, SkillLevel.BEGINNER));
    }

    private String normalizeMode(String mode) {
        if (mode != null) {
            String upper = mode.trim().toUpperCase();
            if (upper.equals("ONLINE") || upper.equals("IN_PERSON") || upper.equals("ANY")) {
                return upper;
            }
        }
        return "ANY";
    }
}
