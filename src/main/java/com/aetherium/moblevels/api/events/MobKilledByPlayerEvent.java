package com.aetherium.moblevels.api.events;

import com.aetherium.moblevels.data.MobRank;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

/** Fired when a player kills a mob whose level is managed by AML. */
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
        this.level = Math.max(1, level);
        this.rank = rank;
        this.xpMultiplier = Double.isFinite(xpMultiplier) ? Math.max(0.0, xpMultiplier) : 1.0;
    }
    @NotNull public LivingEntity getMob() { return mob; }
    @NotNull public Player getKiller() { return killer; }
    public int getLevel() { return level; }
    @NotNull public MobRank getRank() { return rank; }
    public double getXpMultiplier() { return xpMultiplier; }
    public double getXpScale() { return xpScale; }
    public double getEffectiveXpMultiplier() { return xpMultiplier * xpScale; }
    public void setXpScale(double scale) { xpScale = Double.isFinite(scale) ? Math.max(0.0, scale) : 0.0; }
    @NotNull @Override public HandlerList getHandlers() { return HANDLERS; }
    @NotNull public static HandlerList getHandlerList() { return HANDLERS; }
}