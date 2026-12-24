package com.aetherium.moblevels.api.events;

import com.aetherium.moblevels.data.MobRank;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

/** Fired after a player kills a mob managed by AETHERIUM-MOB-LEVELS. */
public final class MobKilledByPlayerEvent extends Event {
    private static final HandlerList HANDLERS = new HandlerList();
    private final LivingEntity mob;
    private final Player killer;
    private final int level;
    private final MobRank rank;
    private final double xpMultiplier;
    private double xpScale = 1.0;

    public MobKilledByPlayerEvent(@NotNull LivingEntity mob, @NotNull Player killer,
                                  int level, @NotNull MobRank rank, double xpMultiplier) {
        this.mob = mob;
        this.killer = killer;
        this.level = level;
        this.rank = rank;
        this.xpMultiplier = xpMultiplier;
    }
    @NotNull public LivingEntity getMob() { return mob; }
    @NotNull public Player getKiller() { return killer; }
    public int getMobLevel() { return level; }
    @NotNull public MobRank getMobRank() { return rank; }
    public double getXpMultiplier() { return xpMultiplier; }
    public double getXpScale() { return xpScale; }
    public void setXpScale(double xpScale) { this.xpScale = Math.max(0.0, xpScale); }
    public double getEffectiveXpMultiplier() { return xpMultiplier * xpScale; }
    @NotNull @Override public HandlerList getHandlers() { return HANDLERS; }
    @NotNull public static HandlerList getHandlerList() { return HANDLERS; }
}
