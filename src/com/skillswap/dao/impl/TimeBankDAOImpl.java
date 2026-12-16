package com.skillswap.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import com.skillswap.dao.TimeBankDAO;
import com.skillswap.exception.DatabaseException;
import com.skillswap.model.TimeTransaction;
import com.skillswap.model.TimeWallet;
import com.skillswap.model.TransactionType;
import com.skillswap.util.DBConnectionManager;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Skill Swap Time Banking DAO Implementation
 * Author: Khushi
 * Description: JDBC implementation managing time-credit wallets and atomic
 *              credit transfers using explicit database transactions.
 */
public class TimeBankDAOImpl implements TimeBankDAO {

    private final DBConnectionManager dbManager = DBConnectionManager.getInstance();

    @Override
    public TimeWallet getOrCreateWallet(int studentId) {
        String ensureSql = "INSERT IGNORE INTO time_wallets (student_id, balance_credits, total_earned, total_spent) VALUES (?, 5.00, 0.00, 0.00)";
        String selectSql = "SELECT student_id, balance_credits, total_earned, total_spent, updated_at FROM time_wallets WHERE student_id = ?";

        try (Connection conn = dbManager.getConnection()) {
            try (PreparedStatement ins = conn.prepareStatement(ensureSql)) {
                ins.setInt(1, studentId);
                ins.executeUpdate();
            }
            try (PreparedStatement sel = conn.prepareStatement(selectSql)) {
                sel.setInt(1, studentId);
                try (ResultSet rs = sel.executeQuery()) {
                    if (rs.next()) {
                        return new TimeWallet(
                                rs.getInt("student_id"),
                                rs.getDouble("balance_credits"),
                                rs.getDouble("total_earned"),
                                rs.getDouble("total_spent"),
                                rs.getTimestamp("updated_at")
                        );
                    }
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error accessing time wallet: " + e.getMessage(), e);
        }
        return new TimeWallet(studentId, 5.0, 0.0, 0.0, null);
    }

    @Override
    public boolean transferCredits(int fromStudentId, int toStudentId, Integer sessionId,
                                   double credits, String description) {
        String ensureWallet = "INSERT IGNORE INTO time_wallets (student_id, balance_credits, total_earned, total_spent) VALUES (?, 5.00, 0.00, 0.00)";
        String checkBal = "SELECT balance_credits FROM time_wallets WHERE student_id = ? FOR UPDATE";
        String debitSql = "UPDATE time_wallets SET balance_credits = balance_credits - ?, total_spent = total_spent + ? WHERE student_id = ?";
        String creditSql = "UPDATE time_wallets SET balance_credits = balance_credits + ?, total_earned = total_earned + ? WHERE student_id = ?";
        String txSql = "INSERT INTO time_bank_transactions (from_student_id, to_student_id, session_id, credits, transaction_type, description) " +
                       "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = dbManager.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // Ensure both wallets exist
                try (PreparedStatement ins1 = conn.prepareStatement(ensureWallet);
                     PreparedStatement ins2 = conn.prepareStatement(ensureWallet)) {
                    ins1.setInt(1, fromStudentId);
                    ins1.executeUpdate();
                    ins2.setInt(1, toStudentId);
                    ins2.executeUpdate();
                }

                // Lock and check sender balance
                double currentBalance = 0.0;
                try (PreparedStatement chk = conn.prepareStatement(checkBal)) {
                    chk.setInt(1, fromStudentId);
                    try (ResultSet rs = chk.executeQuery()) {
                        if (rs.next()) {
                            currentBalance = rs.getDouble("balance_credits");
                        }
                    }
                }

                if (currentBalance < credits) {
                    conn.rollback();
                    return false;
                }

                // Debit learner
                try (PreparedStatement deb = conn.prepareStatement(debitSql)) {
                    deb.setDouble(1, credits);
                    deb.setDouble(2, credits);
                    deb.setInt(3, fromStudentId);
                    deb.executeUpdate();
                }

                // Credit teacher
                try (PreparedStatement cred = conn.prepareStatement(creditSql)) {
                    cred.setDouble(1, credits);
                    cred.setDouble(2, credits);
                    cred.setInt(3, toStudentId);
                    cred.executeUpdate();
                }

                // Record transaction entry
                try (PreparedStatement tx = conn.prepareStatement(txSql)) {
                    tx.setInt(1, fromStudentId);
                    tx.setInt(2, toStudentId);
                    if (sessionId != null) {
                        tx.setInt(3, sessionId);
                    } else {
                        tx.setNull(3, java.sql.Types.INTEGER);
                    }
                    tx.setDouble(4, credits);
                    tx.setString(5, TransactionType.TEACH_EARN.name());
                    tx.setString(6, description);
                    tx.executeUpdate();
                }

                conn.commit();
                return true;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error transferring time credits: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean creditWallet(int studentId, double credits, TransactionType type, String description) {
        String ensureWallet = "INSERT IGNORE INTO time_wallets (student_id, balance_credits, total_earned, total_spent) VALUES (?, 5.00, 0.00, 0.00)";
        String updateSql = "UPDATE time_wallets SET balance_credits = balance_credits + ?, total_earned = total_earned + ? WHERE student_id = ?";
        String txSql = "INSERT INTO time_bank_transactions (from_student_id, to_student_id, session_id, credits, transaction_type, description) " +
                       "VALUES (NULL, ?, NULL, ?, ?, ?)";

        try (Connection conn = dbManager.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ins = conn.prepareStatement(ensureWallet)) {
                    ins.setInt(1, studentId);
                    ins.executeUpdate();
                }
                try (PreparedStatement upd = conn.prepareStatement(updateSql)) {
                    upd.setDouble(1, credits);
                    upd.setDouble(2, credits);
                    upd.setInt(3, studentId);
                    upd.executeUpdate();
                }
                try (PreparedStatement tx = conn.prepareStatement(txSql)) {
                    tx.setInt(1, studentId);
                    tx.setDouble(2, credits);
                    tx.setString(3, type.name());
                    tx.setString(4, description);
                    tx.executeUpdate();
                }
                conn.commit();
                return true;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error crediting wallet: " + e.getMessage(), e);
        }
    }

    @Override
    public List<TimeTransaction> findTransactionsByStudent(int studentId) {
        List<TimeTransaction> list = new ArrayList<>();
        String sql = "SELECT t.transaction_id, t.from_student_id, u1.full_name AS from_name, " +
                     "t.to_student_id, u2.full_name AS to_name, t.session_id, t.credits, " +
                     "t.transaction_type, t.description, t.created_at " +
                     "FROM time_bank_transactions t " +
                     "LEFT JOIN users u1 ON t.from_student_id = u1.user_id " +
                     "LEFT JOIN users u2 ON t.to_student_id = u2.user_id " +
                     "WHERE t.from_student_id = ? OR t.to_student_id = ? " +
                     "ORDER BY t.created_at DESC, t.transaction_id DESC";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, studentId);
            stmt.setInt(2, studentId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Integer fromId = rs.getInt("from_student_id");
                    if (rs.wasNull()) fromId = null;
                    Integer toId = rs.getInt("to_student_id");
                    if (rs.wasNull()) toId = null;
                    Integer sessId = rs.getInt("session_id");
                    if (rs.wasNull()) sessId = null;

                    list.add(new TimeTransaction(
                            rs.getInt("transaction_id"),
                            fromId,
                            rs.getString("from_name") != null ? rs.getString("from_name") : "System",
                            toId,
                            rs.getString("to_name") != null ? rs.getString("to_name") : "System",
                            sessId,
                            rs.getDouble("credits"),
                            TransactionType.fromString(rs.getString("transaction_type")),
                            rs.getString("description"),
                            rs.getTimestamp("created_at")
                    ));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error loading transaction history: " + e.getMessage(), e);
        }
        return list;
    }
}
