package com.aetherium.moblevels.achievements;

/**
 * Types of damage-based achievements.
 */
public enum AchievementType {
    /** Total cumulative damage dealt to leveled mobs */
    TOTAL_DAMAGE,
    /** Highest single hit damage */
    SINGLE_HIT,
    /** Total damage dealt to a specific rank */
    RANK_DAMAGE,
    /** Number of kills of a specific rank */
    RANK_KILLS,
    /** Number of any leveled mob kills */
    TOTAL_KILLS
}
