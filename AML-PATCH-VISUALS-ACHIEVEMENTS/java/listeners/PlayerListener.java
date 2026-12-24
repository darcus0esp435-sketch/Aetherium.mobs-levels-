package com.aetherium.moblevels.listeners;

import com.aetherium.moblevels.AetheriumMobLevels;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.jetbrains.annotations.NotNull;

/**
 * Loads/saves player achievement data.
 */
public final class PlayerListener implements Listener {

    private final AetheriumMobLevels plugin;

    public PlayerListener(AetheriumMobLevels plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(@NotNull PlayerJoinEvent event) {
        // Preload stats into cache
        plugin.getAchievementManager().getStats(event.getPlayer());
    }

    @EventHandler
    public void onQuit(@NotNull PlayerQuitEvent event) {
        plugin.getAchievementManager().unloadPlayer(event.getPlayer().getUniqueId());
    }
}
