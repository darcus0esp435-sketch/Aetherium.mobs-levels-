package com.aetherium.moblevels.integration;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Entity;
import java.util.Locale;
import java.util.Optional;

/** Reads AETHERIUM-ENTIDADES 0.7.x scoreboard tags. */
public final class AetheriumCreatureHook {
    public static final String ROOT_TAG = "aetherium_creature";
    public static final String PREFIX = ROOT_TAG + ":";
    private final FileConfiguration config;

    public AetheriumCreatureHook(FileConfiguration config) { this.config = config; }

    public boolean isAetheriumCreature(Entity entity) {
        return entity.getScoreboardTags().contains(ROOT_TAG) || shortId(entity).isPresent();
    }

    public Optional<String> shortId(Entity entity) {
        return entity.getScoreboardTags().stream()
                .filter(tag -> tag.startsWith(PREFIX))
                .map(tag -> tag.substring(PREFIX.length()).trim().toLowerCase(Locale.ROOT))
                .filter(id -> !id.isEmpty()).findFirst();
    }

    public Optional<LevelHint> levelHint(Entity entity) {
        return shortId(entity).flatMap(id -> {
            ConfigurationSection section = config.getConfigurationSection("aetherium-creatures." + id);
            if (section == null) return Optional.empty();
            int min = Math.max(1, section.getInt("min", 1));
            int max = Math.max(min, section.getInt("max", min));
            return Optional.of(new LevelHint(id, min, max, section.getString("preferred-rank", "NORMAL")));
        });
    }

    public record LevelHint(String shortId, int minLevel, int maxLevel, String preferredRank) {}
}