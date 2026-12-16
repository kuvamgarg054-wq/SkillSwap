package com.skillswap.service;

import java.util.List;
import com.skillswap.dao.TimeBankDAO;
import com.skillswap.dao.impl.TimeBankDAOImpl;
import com.skillswap.exception.InsufficientCreditsException;
import com.skillswap.exception.ValidationException;
import com.skillswap.model.NotificationType;
import com.skillswap.model.TimeTransaction;
import com.skillswap.model.TimeWallet;
import com.skillswap.model.TransactionType;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Skill Swap Time Banking Service
 * Author: Khushi
 * Description: Manages student time-credit wallets, credit transfers on session completion,
 *              validation against negative/insufficient balances, and ledger history.
 *              Rule: 1.00 credit = 60 minutes of peer mentoring.
 */
public class TimeBankService {

    private final TimeBankDAO timeBankDAO;
    private final NotificationService notificationService;

    public TimeBankService() {
        this.timeBankDAO = new TimeBankDAOImpl();
        this.notificationService = new NotificationService();
    }

    public TimeBankService(TimeBankDAO timeBankDAO, NotificationService notificationService) {
        this.timeBankDAO = timeBankDAO;
        this.notificationService = notificationService;
    }

    /**
     * Retrieves or initializes a student's time-credit wallet.
     */
    public TimeWallet getWallet(int studentId) {
        return timeBankDAO.getOrCreateWallet(studentId);
    }

    /**
     * Calculates credits required for a session duration (rounded to 2 decimal places).
     */
    public double calculateCreditsForDuration(int durationMinutes) {
        double raw = durationMinutes / 60.0;
        return Math.round(raw * 100.0) / 100.0;
    }

    /**
     * Transfers credits from learner to teacher when a 1-on-1 study session completes.
     * Prevents invalid or insufficient-balance transactions.
     */
    public boolean processSessionCredits(int teacherId, int learnerId, int sessionId,
                                         int durationMinutes, String skillName)
            throws InsufficientCreditsException, ValidationException {

        if (teacherId == learnerId) {
            throw new ValidationException("Cannot transfer time credits between the same student.");
        }
        if (durationMinutes <= 0) {
            throw new ValidationException("Session duration must be positive to compute credits.");
        }

        double credits = calculateCreditsForDuration(durationMinutes);
        TimeWallet learnerWallet = timeBankDAO.getOrCreateWallet(learnerId);
        if (learnerWallet.getBalanceCredits() < credits) {
            throw new InsufficientCreditsException(
                    String.format("Learner (Student #%d) has insufficient time credits (Available: %.2f, Required: %.2f).",
                            learnerId, learnerWallet.getBalanceCredits(), credits));
        }

        String desc = String.format("Session #%d (%s, %d mins)", sessionId,
                skillName != null ? skillName : "Skill Swap", durationMinutes);

        boolean ok = timeBankDAO.transferCredits(learnerId, teacherId, sessionId, credits, desc);
        if (!ok) {
            throw new InsufficientCreditsException("Credit transfer failed due to insufficient balance.");
        }

        notificationService.sendNotification(teacherId, NotificationType.SYSTEM,
                "Time Credits Earned", String.format("You earned +%.2f credits for teaching %s.", credits, desc));
        notificationService.sendNotification(learnerId, NotificationType.SYSTEM,
                "Time Credits Spent", String.format("You spent %.2f credits for learning %s.", credits, desc));
        return true;
    }

    /**
     * Awards teaching credits to a group session host based on attendee count.
     */
    public boolean awardGroupTeachingCredits(int hostId, int groupSessionId, int attendedCount, String title) {
        if (attendedCount <= 0) return false;
        double bonusCredits = Math.round((0.5 * attendedCount) * 100.0) / 100.0;
        String desc = String.format("Hosted Group Session #%d '%s' (%d attendees)", groupSessionId, title, attendedCount);
        boolean ok = timeBankDAO.creditWallet(hostId, bonusCredits, TransactionType.TEACH_EARN, desc);
        if (ok) {
            notificationService.sendNotification(hostId, NotificationType.GROUP_ACTIVITY,
                    "Group Teaching Credits Awarded",
                    String.format("Earned +%.2f credits for %s.", bonusCredits, desc));
        }
        return ok;
    }

    /**
     * Retrieves all time-banking transactions involving a student.
     */
    public List<TimeTransaction> getTransactionHistory(int studentId) {
        return timeBankDAO.findTransactionsByStudent(studentId);
    }
}
