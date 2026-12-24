package com.aetherium.moblevels.config;

import org.jetbrains.annotations.NotNull;

/**
 * Configuration for a single rank.
 */
public final class RankConfig {

    private final String display;
    private final double healthMultiplier;
    private final double damageMultiplier;
    private final double defenseMultiplier;
    private final double speedMultiplier;
    private final double xpMultiplier;
    private final double weight;
    private final boolean glow;
    private final String customNameColor;

    public RankConfig(
            @NotNull String display,
            double healthMultiplier,
            double damageMultiplier,
            double defenseMultiplier,
            double speedMultiplier,
            double xpMultiplier,
            double weight,
            boolean glow,
            @NotNull String customNameColor
    ) {
        this.display = display;
        this.healthMultiplier = healthMultiplier;
        this.damageMultiplier = damageMultiplier;
        this.defenseMultiplier = defenseMultiplier;
        this.speedMultiplier = speedMultiplier;
        this.xpMultiplier = xpMultiplier;
        this.weight = Math.max(0.0, weight);
        this.glow = glow;
        this.customNameColor = customNameColor;
    }

    @NotNull
    public String getDisplay() {
        return display;
    }

    public double getHealthMultiplier() {
        return healthMultiplier;
    }

    public double getDamageMultiplier() {
        return damageMultiplier;
    }

    public double getDefenseMultiplier() {
        return defenseMultiplier;
    }

    public double getSpeedMultiplier() {
        return speedMultiplier;
    }

    public double getXpMultiplier() {
        return xpMultiplier;
    }

    public double getWeight() {
        return weight;
    }

    public boolean isGlow() {
        return glow;
    }

    @NotNull
    public String getCustomNameColor() {
        return customNameColor;
    }
}
