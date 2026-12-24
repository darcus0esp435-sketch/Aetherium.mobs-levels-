package com.aetherium.moblevels.api.events;

import com.aetherium.moblevels.data.MobRank;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.entity.EntityEvent;
import org.jetbrains.annotations.NotNull;

/**
 * Called when a level and rank are about to be assigned to a mob.
 * Cancellable. Level and rank can be modified by listeners.
 */
public class MobLevelAssignEvent extends EntityEvent implements Cancellable {

    private static final HandlerList HANDLERS = new HandlerList();

    private int level;
    private MobRank rank;
    private boolean cancelled;

    public MobLevelAssignEvent(@NotNull LivingEntity entity, int level, @NotNull MobRank rank) {
        super(entity);
        this.level = level;
        this.rank = rank;
        this.cancelled = false;
    }

    @NotNull
    @Override
    public LivingEntity getEntity() {
        return (LivingEntity) super.getEntity();
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = Math.max(1, level);
    }

    @NotNull
    public MobRank getRank() {
        return rank;
    }

    public void setRank(@NotNull MobRank rank) {
        this.rank = rank;
    }

    @Override
    public boolean isCancelled() {
        return cancelled;
    }

    @Override
    public void setCancelled(boolean cancel) {
        this.cancelled = cancel;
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
