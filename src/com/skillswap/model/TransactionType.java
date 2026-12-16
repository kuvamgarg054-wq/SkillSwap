package com.skillswap.model;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Skill Swap Time Banking
 * Author: Khushi
 * Description: Enum categorizing time-credit transactions.
 */
public enum TransactionType {
    INITIAL_BONUS,
    TEACH_EARN,
    LEARN_SPEND,
    ADMIN_ADJUSTMENT;

    public static TransactionType fromString(String str) {
        if (str != null) {
            for (TransactionType tt : values()) {
                if (tt.name().equalsIgnoreCase(str.trim())) {
                    return tt;
                }
            }
        }
        return TEACH_EARN;
    }
}
