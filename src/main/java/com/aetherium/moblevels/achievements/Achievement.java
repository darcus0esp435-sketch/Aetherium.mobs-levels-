package com.aetherium.moblevels.achievements;

import com.aetherium.moblevels.data.MobRank;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Definition of a single achievement loaded from config.
 */
public final class Achievement {

    private final String id;
    private final String name;
    private final String description;
    private final AchievementType type;
    private final double target;
    private final @Nullable MobRank rankFilter;
    private final String unlockMessage;
    private final int priority;
    private final AchievementReward reward;

    public Achievement(
            @NotNull String id,
            @NotNull String name,
            @NotNull String description,
            @NotNull AchievementType type,
            double target,
            @Nullable MobRank rankFilter,
            @NotNull String unlockMessage,
            int priority,
            @NotNull AchievementReward reward
    ) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.type = type;
        this.target = target;
        this.rankFilter = rankFilter;
        this.unlockMessage = unlockMessage;
        this.priority = priority;
        this.reward = reward;
    }

    @NotNull public String getId() { return id; }
    @NotNull public String getName() { return name; }
    @NotNull public String getDescription() { return description; }
    @NotNull public AchievementType getType() { return type; }
    public double getTarget() { return target; }
    @Nullable public MobRank getRankFilter() { return rankFilter; }
    @NotNull public String getUnlockMessage() { return unlockMessage; }
    public int getPriority() { return priority; }
    @NotNull public AchievementReward getReward() { return reward; }
}
