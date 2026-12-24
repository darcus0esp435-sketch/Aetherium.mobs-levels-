package com.aetherium.moblevels.api.events;

import com.aetherium.moblevels.data.MobRank;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.HandlerList;
import org.bukkit.event.entity.EntityEvent;
import org.jetbrains.annotations.NotNull;

/**
 * Called after stats have been applied to a leveled mob.
 * Informative only (not cancellable).
 */
public class MobStatsApplyEvent extends EntityEvent {

    private static final HandlerList HANDLERS = new HandlerList();

    private final int level;
    private final MobRank rank;

    public MobStatsApplyEvent(@NotNull LivingEntity entity, int level, @NotNull MobRank rank) {
        super(entity);
        this.level = level;
        this.rank = rank;
    }

    @NotNull
    @Override
    public LivingEntity getEntity() {
        return (LivingEntity) super.getEntity();
    }

    public int getLevel() {
        return level;
    }

    @NotNull
    public MobRank getRank() {
        return rank;
    }

    @NotNull
    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    @NotNull
    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
