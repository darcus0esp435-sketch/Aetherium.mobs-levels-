package com.aetherium.moblevels.config;

import com.aetherium.moblevels.data.MobRank;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

/**
 * Per-species configuration loaded from config.yml.
 */
public final class SpeciesConfig {

    private final boolean enabled;
    private final int minLevel;
    private final int maxLevel;
    private final @Nullable Integer fixedLevel;
    private final Map<MobRank, Double> rankWeights;

    public SpeciesConfig(
            boolean enabled,
            int minLevel,
            int maxLevel,
            @Nullable Integer fixedLevel,
            @Nullable Map<MobRank, Double> rankWeights
    ) {
        this.enabled = enabled;
        this.minLevel = Math.max(1, minLevel);
        this.maxLevel = Math.max(this.minLevel, maxLevel);
        this.fixedLevel = fixedLevel;
        this.rankWeights = rankWeights == null
                ? Collections.emptyMap()
                : Collections.unmodifiableMap(new EnumMap<>(rankWeights));
    }

    public boolean isEnabled() {
        return enabled;
    }

    public int getMinLevel() {
        return minLevel;
    }

    public int getMaxLevel() {
        return maxLevel;
    }

    @Nullable
    public Integer getFixedLevel() {
        return fixedLevel;
    }

    public boolean hasFixedLevel() {
        return fixedLevel != null;
    }

    @NotNull
    public Map<MobRank, Double> getRankWeights() {
        return rankWeights;
    }

    public boolean hasCustomRankWeights() {
        return !rankWeights.isEmpty();
    }
}
