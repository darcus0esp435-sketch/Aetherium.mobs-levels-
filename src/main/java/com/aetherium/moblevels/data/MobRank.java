package com.aetherium.moblevels.data;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Rank categories for leveled mobs.
 */
public enum MobRank {
    NORMAL,
    ELITE,
    CHAMPION,
    BOSS,
    WORLD_BOSS;

    @Nullable
    public static MobRank fromString(@Nullable String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return valueOf(value.trim().toUpperCase().replace(' ', '_'));
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    @NotNull
    public String displayKey() {
        return name();
    }
}
