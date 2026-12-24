package com.aetherium.moblevels.listeners;

import com.aetherium.moblevels.AetheriumMobLevels;
import com.aetherium.moblevels.config.PluginConfig;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mob;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityBreedEvent;
import org.bukkit.event.world.EntitiesLoadEvent;
import org.jetbrains.annotations.NotNull;

/**
 * Listens for mob spawns and chunk loads to assign or restore levels.
 */
public final class EntityListener implements Listener {

    private final AetheriumMobLevels plugin;

    public EntityListener(AetheriumMobLevels plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onCreatureSpawn(@NotNull CreatureSpawnEvent event) {
        if (!(event.getEntity() instanceof Mob mob)) {
            return;
        }

        PluginConfig config = plugin.getPluginConfig();
        CreatureSpawnEvent.SpawnReason reason = event.getSpawnReason();

        // Decide whether this spawn reason should receive a level
        boolean shouldAssign = switch (reason) {
            case NATURAL, REINFORCEMENTS, PATROL, RAID, VILLAGE_INVASION,
                 NETHER_PORTAL, DEFAULT -> true;
            case SPAWNER, SPAWNER_EGG -> config.isAssignToSpawnEggs();
            case CUSTOM, COMMAND -> config.isAssignToCommands() || config.isAssignToPluginSpawned();
            case BREEDING -> config.isAssignToBred();
            case EGG, DISPENSE_EGG -> config.isAssignToSpawnEggs();
            default -> config.isAssignToPluginSpawned();
        };

        if (!shouldAssign) {
            return;
        }

        // Run next tick so other plugins can finish setup
        plugin.getServer().getScheduler().runTask(plugin, () -> {
            if (mob.isValid() && !mob.isDead()) {
                plugin.getLevelManager().tryAssignLevel(mob);
            }
        });
    }

    /**
     * When chunks load, restore stats for already-leveled mobs
     * (PDC data is already there; we just re-apply attributes).
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEntitiesLoad(@NotNull EntitiesLoadEvent event) {
        for (var entity : event.getEntities()) {
            if (entity instanceof LivingEntity living && living instanceof Mob) {
                if (plugin.getLevelManager().hasLevel(living)) {
                    Integer level = plugin.getLevelManager().getLevel(living);
                    var rank = plugin.getLevelManager().getRank(living);
                    if (level != null && rank != null) {
                        plugin.getStatManager().applyStats(living, level, rank);
                        plugin.getLevelManager().updateDisplayName(living, level, rank);
                    }
                }
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBreed(@NotNull EntityBreedEvent event) {
        if (!plugin.getPluginConfig().isAssignToBred()) {
            return;
        }
        if (event.getEntity() instanceof Mob mob) {
            plugin.getServer().getScheduler().runTask(plugin, () -> {
                if (mob.isValid() && !mob.isDead()) {
                    plugin.getLevelManager().tryAssignLevel(mob);
                }
            });
        }
    }
}
