package com.skillswap.dao;

import java.util.List;
import com.skillswap.model.TimeTransaction;
import com.skillswap.model.TimeWallet;
import com.skillswap.model.TransactionType;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Skill Swap Time Banking DAO
 * Author: Khushi
 * Description: Data Access Object interface for managing time-credit wallets
 *              and atomic credit transfer transactions.
 */
public interface TimeBankDAO {

    /**
     * Retrieves a student's wallet, creating one with starter credits if missing.
     */
    TimeWallet getOrCreateWallet(int studentId);

    /**
     * Atomically transfers credits from learner to teacher inside a JDBC transaction
     * and records transaction ledger entries.
     */
    boolean transferCredits(int fromStudentId, int toStudentId, Integer sessionId,
                            double credits, String description);

    /**
     * Awards bonus or admin adjustment credits directly to a student's wallet.
     */
    boolean creditWallet(int studentId, double credits, TransactionType type, String description);

    /**
     * Retrieves credit transaction history involving a student.
     */
    List<TimeTransaction> findTransactionsByStudent(int studentId);
}
