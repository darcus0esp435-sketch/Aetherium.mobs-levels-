package com.aetherium.moblevels.managers;

import com.aetherium.moblevels.AetheriumMobLevels;
import com.aetherium.moblevels.config.PluginConfig;
import com.aetherium.moblevels.data.MobRank;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.LivingEntity;
import org.bukkit.scheduler.BukkitTask;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Ambient particle effects for high-rank mobs.
 */
public final class VisualEffectsManager {

    private final AetheriumMobLevels plugin;
    private final Map<UUID, MobRank> tracked = new ConcurrentHashMap<>();
    private BukkitTask task;

    public VisualEffectsManager(AetheriumMobLevels plugin) {
        this.plugin = plugin;
    }

    public void start() {
        if (task != null) return;
        // Every 15 ticks (~0.75s)
        task = plugin.getServer().getScheduler().runTaskTimer(plugin, this::tick, 20L, 15L);
    }

    public void stop() {
        if (task != null) {
            task.cancel();
            task = null;
        }
        tracked.clear();
    }

    public void track(@NotNull LivingEntity entity, @NotNull MobRank rank) {
        PluginConfig config = plugin.getPluginConfig();
        if (!config.isParticlesEnabled()) return;
        if (!config.getParticleRanks().contains(rank)) return;
        tracked.put(entity.getUniqueId(), rank);
    }

    public void untrack(@NotNull UUID id) {
        tracked.remove(id);
    }

    private void tick() {
        if (!plugin.getPluginConfig().isParticlesEnabled()) return;

        tracked.entrySet().removeIf(entry -> {
            var entity = plugin.getServer().getEntity(entry.getKey());
            if (!(entity instanceof LivingEntity living) || !living.isValid() || living.isDead()) {
                return true;
            }
            // Only play if a player is nearby (performance)
            boolean nearby = living.getWorld().getPlayers().stream()
                    .anyMatch(p -> p.getLocation().distanceSquared(living.getLocation()) < 32 * 32);
            if (!nearby) return false;

            spawnParticles(living, entry.getValue());
            return false;
        });
    }

    private void spawnParticles(@NotNull LivingEntity entity, @NotNull MobRank rank) {
        Location loc = entity.getLocation().add(0, entity.getHeight() * 0.5, 0);
        switch (rank) {
            case ELITE -> entity.getWorld().spawnParticle(
                    Particle.HAPPY_VILLAGER, loc, 3, 0.4, 0.5, 0.4, 0.01);
            case CHAMPION -> entity.getWorld().spawnParticle(
                    Particle.ENCHANT, loc, 8, 0.5, 0.6, 0.5, 0.3);
            case BOSS -> {
                entity.getWorld().spawnParticle(
                        Particle.FLAME, loc, 6, 0.4, 0.5, 0.4, 0.01);
                entity.getWorld().spawnParticle(
                        Particle.SMOKE, loc, 4, 0.3, 0.4, 0.3, 0.01);
            }
            case WORLD_BOSS -> {
                entity.getWorld().spawnParticle(
                        Particle.SOUL_FIRE_FLAME, loc, 10, 0.6, 0.7, 0.6, 0.02);
                entity.getWorld().spawnParticle(
                        Particle.SCULK_SOUL, loc, 4, 0.4, 0.5, 0.4, 0.01);
            }
            default -> {
            }
        }
    }
}
