package com.aetherium.moblevels.achievements;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Rewards granted when an achievement is unlocked.
 * Supports: console commands, player commands, XP, messages.
 */
public final class AchievementReward {

    private final List<String> consoleCommands;
    private final List<String> playerCommands;
    private final List<String> messages;
    private final int experience;
    private final int experienceLevels;

    public AchievementReward(
            @NotNull List<String> consoleCommands,
            @NotNull List<String> playerCommands,
            @NotNull List<String> messages,
            int experience,
            int experienceLevels
    ) {
        this.consoleCommands = List.copyOf(consoleCommands);
        this.playerCommands = List.copyOf(playerCommands);
        this.messages = List.copyOf(messages);
        this.experience = Math.max(0, experience);
        this.experienceLevels = Math.max(0, experienceLevels);
    }

    public static AchievementReward empty() {
        return new AchievementReward(List.of(), List.of(), List.of(), 0, 0);
    }

    public boolean isEmpty() {
        return consoleCommands.isEmpty()
                && playerCommands.isEmpty()
                && messages.isEmpty()
                && experience == 0
                && experienceLevels == 0;
    }

    /**
     * Apply all rewards to the player. Must be called on the main thread.
     */
    public void grant(@NotNull Player player, @NotNull String achievementName) {
        // Messages
        for (String raw : messages) {
            String msg = applyPlaceholders(raw, player, achievementName);
            player.sendMessage(org.bukkit.ChatColor.translateAlternateColorCodes('&', msg));
        }

        // XP points
        if (experience > 0) {
            player.giveExp(experience);
        }

        // XP levels
        if (experienceLevels > 0) {
            player.giveExpLevels(experienceLevels);
        }

        // Console commands (run as server)
        for (String raw : consoleCommands) {
            String cmd = applyPlaceholders(raw, player, achievementName);
            if (cmd.startsWith("/")) cmd = cmd.substring(1);
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), cmd);
        }

        // Player commands (run as player)
        for (String raw : playerCommands) {
            String cmd = applyPlaceholders(raw, player, achievementName);
            if (cmd.startsWith("/")) cmd = cmd.substring(1);
            player.performCommand(cmd);
        }
    }

    private static String applyPlaceholders(String input, Player player, String achievementName) {
        return input
                .replace("{player}", player.getName())
                .replace("{uuid}", player.getUniqueId().toString())
                .replace("{name}", achievementName)
                .replace("{displayname}", player.getDisplayName());
    }

    @NotNull public List<String> getConsoleCommands() { return consoleCommands; }
    @NotNull public List<String> getPlayerCommands() { return playerCommands; }
    @NotNull public List<String> getMessages() { return messages; }
    public int getExperience() { return experience; }
    public int getExperienceLevels() { return experienceLevels; }

    /**
     * Builder-style loader from config lists.
     */
    public static AchievementReward fromConfig(
            List<String> consoleCommands,
            List<String> playerCommands,
            List<String> messages,
            int experience,
            int experienceLevels
    ) {
        return new AchievementReward(
                consoleCommands != null ? consoleCommands : List.of(),
                playerCommands != null ? playerCommands : List.of(),
                messages != null ? messages : List.of(),
                experience,
                experienceLevels
        );
    }
}
