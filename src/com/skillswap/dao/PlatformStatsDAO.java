package com.skillswap.dao;

import com.skillswap.model.PlatformStatistics;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Student Statistics DAO Interface
 * Author: Purva
 * Description: Data Access Object interface for calculating platform aggregates and metrics.
 */
public interface PlatformStatsDAO {

    /**
     * Aggregates platform-wide metrics from database tables.
     */
    PlatformStatistics calculatePlatformStatistics();
}
