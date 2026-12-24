package com.aetherium.moblevels.data;

import org.bukkit.entity.EntityType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Immutable snapshot of a mob's level data.
 * Used by the public API and events.
 */
public final class MobProfile {

    private final EntityType type;
    private final int level;
    private final MobRank rank;
    private final boolean special; // fixed-level or boss category

    public MobProfile(@NotNull EntityType type, int level, @NotNull MobRank rank, boolean special) {
        this.type = type;
        this.level = level;
        this.rank = rank;
        this.special = special;
    }

    @NotNull
    public EntityType getType() {
        return type;
    }

    public int getLevel() {
        return level;
    }

    @NotNull
    public MobRank getRank() {
        return rank;
    }

    public boolean isSpecial() {
        return special;
    }

    public boolean isBoss() {
        return rank == MobRank.BOSS || rank == MobRank.WORLD_BOSS;
    }

    @Override
    public String toString() {
        return "MobProfile{type=" + type + ", level=" + level + ", rank=" + rank + ", special=" + special + '}';
    }
}
