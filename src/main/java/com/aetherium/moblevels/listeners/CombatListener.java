package com.aetherium.moblevels.listeners;

import com.aetherium.moblevels.AetheriumMobLevels;
import com.aetherium.moblevels.api.events.MobKilledByPlayerEvent;
import com.aetherium.moblevels.data.MobRank;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Handles combat-related visuals and achievement tracking.
 */
public final class CombatListener implements Listener {

    private final AetheriumMobLevels plugin;

    public CombatListener(AetheriumMobLevels plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDamage(@NotNull EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof LivingEntity target)) return;
        if (!plugin.getLevelManager().hasLevel(target)) return;

        Player player = resolvePlayer(event);
        double damage = event.getFinalDamage();
        boolean critical = damage >= 8.0;

        plugin.getDamageIndicatorManager().spawn(target, damage, critical);

        if (player != null) {
            plugin.getBossBarManager().onCombat(player, target);

            MobRank rank = plugin.getLevelManager().getRank(target);
            if (rank != null) {
                plugin.getAchievementManager().recordDamage(player, damage, rank);
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDeath(@NotNull EntityDeathEvent event) {
        LivingEntity entity = event.getEntity();
        if (!plugin.getLevelManager().hasLevel(entity)) return;

        plugin.getVisualEffectsManager().untrack(entity.getUniqueId());

        Player killer = entity.getKiller();
        if (killer != null) {
            Integer level = plugin.getLevelManager().getLevel(entity);
            MobRank rank = plugin.getLevelManager().getRank(entity);
            if (rank != null && level != null) {
                plugin.getAchievementManager().recordKill(killer, rank);
                double xpMultiplier = plugin.getAPI().getXpMultiplier(entity);
                plugin.getServer().getPluginManager().callEvent(
                        new MobKilledByPlayerEvent(entity, killer, level, rank, xpMultiplier)
                );
            }
        }
    }

    @Nullable
    private Player resolvePlayer(@NotNull EntityDamageByEntityEvent event) {
        if (event.getDamager() instanceof Player p) {
            return p;
        }
        if (event.getDamager() instanceof Projectile proj
                && proj.getShooter() instanceof Player p) {
            return p;
        }
        return null;
    }
}
