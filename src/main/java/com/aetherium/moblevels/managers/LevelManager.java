package com.aetherium.moblevels.managers;

import com.aetherium.moblevels.AetheriumMobLevels;
import com.aetherium.moblevels.api.events.MobLevelAssignEvent;
import com.aetherium.moblevels.config.PluginConfig;
import com.aetherium.moblevels.config.RankConfig;
import com.aetherium.moblevels.config.SpeciesConfig;
import com.aetherium.moblevels.data.MobProfile;
import com.aetherium.moblevels.data.MobRank;
import com.aetherium.moblevels.util.Keys;
import org.bukkit.Bukkit;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mob;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Handles level and rank assignment, persistence and retrieval.
 */
public final class LevelManager {

    private final AetheriumMobLevels plugin;

    public LevelManager(AetheriumMobLevels plugin) {
        this.plugin = plugin;
    }

    /**
     * Returns true if this entity already has a level assigned (and persisted).
     */
    public boolean hasLevel(@NotNull LivingEntity entity) {
        return entity.getPersistentDataContainer().has(Keys.ASSIGNED, PersistentDataType.BYTE);
    }

    @Nullable
    public Integer getLevel(@NotNull LivingEntity entity) {
        PersistentDataContainer pdc = entity.getPersistentDataContainer();
        if (!pdc.has(Keys.LEVEL, PersistentDataType.INTEGER)) {
            return null;
        }
        return pdc.get(Keys.LEVEL, PersistentDataType.INTEGER);
    }

    @Nullable
    public MobRank getRank(@NotNull LivingEntity entity) {
        PersistentDataContainer pdc = entity.getPersistentDataContainer();
        if (!pdc.has(Keys.RANK, PersistentDataType.STRING)) {
            return null;
        }
        return MobRank.fromString(pdc.get(Keys.RANK, PersistentDataType.STRING));
    }

    @Nullable
    public MobProfile getProfile(@NotNull LivingEntity entity) {
        Integer level = getLevel(entity);
        MobRank rank = getRank(entity);
        if (level == null || rank == null) {
            return null;
        }
        boolean special = rank == MobRank.BOSS || rank == MobRank.WORLD_BOSS
                || plugin.getPluginConfig().getSpeciesConfigOrDefault(entity.getType()).hasFixedLevel();
        return new MobProfile(entity.getType(), level, rank, special);
    }

    /**
     * Assigns a level and rank to a newly spawned mob if it does not already have one.
     * Fires {@link MobLevelAssignEvent} (cancellable).
     *
     * @return true if a level was assigned
     */
    public boolean tryAssignLevel(@NotNull LivingEntity entity) {
        if (!(entity instanceof Mob)) {
            return false;
        }
        if (hasLevel(entity)) {
            // Already assigned - just re-apply stats in case of chunk reload
            Integer level = getLevel(entity);
            MobRank rank = getRank(entity);
            if (level != null && rank != null) {
                plugin.getStatManager().applyStats(entity, level, rank);
                updateDisplayName(entity, level, rank);
            }
            return false;
        }

        PluginConfig config = plugin.getPluginConfig();
        SpeciesConfig species = config.getSpeciesConfigOrDefault(entity.getType());
        var creatureHint = plugin.getCreatureHook().levelHint(entity);
        if (!species.isEnabled() && creatureHint.isEmpty()) {
            return false;
        }

        int level;
        MobRank rank;
        if (creatureHint.isPresent()) {
            var hint = creatureHint.get();
            level = ThreadLocalRandom.current().nextInt(hint.minLevel(), hint.maxLevel() + 1);
            rank = MobRank.fromString(hint.preferredRank());
            if (rank == null) rank = rollRank(species);
            if (config.isDebug()) {
                plugin.getLogger().info("Applied AETHERIUM-ENTIDADES profile " + hint.shortId()
                        + " (" + hint.minLevel() + "-" + hint.maxLevel() + ", " + rank + ")");
            }
        } else if (species.hasFixedLevel()) {
            level = species.getFixedLevel();
            rank = rollRank(species);
        } else {
            int min = species.getMinLevel();
            int max = species.getMaxLevel();
            level = ThreadLocalRandom.current().nextInt(min, max + 1);
            rank = rollRank(species);
        }

        // Fire event
        MobLevelAssignEvent event = new MobLevelAssignEvent(entity, level, rank);
        Bukkit.getPluginManager().callEvent(event);
        if (event.isCancelled()) {
            return false;
        }
        level = event.getLevel();
        rank = event.getRank();

        // Persist
        PersistentDataContainer pdc = entity.getPersistentDataContainer();
        pdc.set(Keys.LEVEL, PersistentDataType.INTEGER, level);
        pdc.set(Keys.RANK, PersistentDataType.STRING, rank.name());
        pdc.set(Keys.ASSIGNED, PersistentDataType.BYTE, (byte) 1);

        // Store original base attributes once
        storeOriginalAttributes(entity);

        // Apply stats
        plugin.getStatManager().applyStats(entity, level, rank);

        // Visuals
        updateDisplayName(entity, level, rank);
        RankConfig rankCfg = config.getRankConfig(rank);
        if (rankCfg.isGlow()) {
            entity.setGlowing(true);
        }
        plugin.getVisualEffectsManager().track(entity, rank);

        if (config.isDebug()) {
            plugin.getLogger().info("Assigned level " + level + " (" + rank + ") to " + entity.getType());
        }
        return true;
    }


    /**
     * Manually set level and rank (admin command / API).
     */
    public void setLevelAndRank(@NotNull LivingEntity entity, int level, @NotNull MobRank rank) {
        level = Math.max(1, Math.min(1000, level));

        PersistentDataContainer pdc = entity.getPersistentDataContainer();
        if (!pdc.has(Keys.ORIGINAL_MAX_HEALTH, PersistentDataType.DOUBLE)) {
            storeOriginalAttributes(entity);
        }

        pdc.set(Keys.LEVEL, PersistentDataType.INTEGER, level);
        pdc.set(Keys.RANK, PersistentDataType.STRING, rank.name());
        pdc.set(Keys.ASSIGNED, PersistentDataType.BYTE, (byte) 1);

        plugin.getStatManager().applyStats(entity, level, rank);
        updateDisplayName(entity, level, rank);

        RankConfig rankCfg = plugin.getPluginConfig().getRankConfig(rank);
        entity.setGlowing(rankCfg.isGlow());
        plugin.getVisualEffectsManager().track(entity, rank);
    }

    private void storeOriginalAttributes(@NotNull LivingEntity entity) {
        PersistentDataContainer pdc = entity.getPersistentDataContainer();
        // Only store once
        if (pdc.has(Keys.ORIGINAL_MAX_HEALTH, PersistentDataType.DOUBLE)) {
            return;
        }

        AttributeInstance maxHealth = entity.getAttribute(Attribute.MAX_HEALTH);
        if (maxHealth != null) {
            pdc.set(Keys.ORIGINAL_MAX_HEALTH, PersistentDataType.DOUBLE, maxHealth.getBaseValue());
        }
        AttributeInstance damage = entity.getAttribute(Attribute.ATTACK_DAMAGE);
        if (damage != null) {
            pdc.set(Keys.ORIGINAL_DAMAGE, PersistentDataType.DOUBLE, damage.getBaseValue());
        }
        AttributeInstance armor = entity.getAttribute(Attribute.ARMOR);
        if (armor != null) {
            pdc.set(Keys.ORIGINAL_ARMOR, PersistentDataType.DOUBLE, armor.getBaseValue());
        }
        AttributeInstance toughness = entity.getAttribute(Attribute.ARMOR_TOUGHNESS);
        if (toughness != null) {
            pdc.set(Keys.ORIGINAL_TOUGHNESS, PersistentDataType.DOUBLE, toughness.getBaseValue());
        }
        AttributeInstance speed = entity.getAttribute(Attribute.MOVEMENT_SPEED);
        if (speed != null) {
            pdc.set(Keys.ORIGINAL_SPEED, PersistentDataType.DOUBLE, speed.getBaseValue());
        }
    }

    private MobRank rollRank(@NotNull SpeciesConfig species) {
        Map<MobRank, Double> weights;
        if (species.hasCustomRankWeights()) {
            weights = species.getRankWeights();
        } else {
            weights = new java.util.EnumMap<>(MobRank.class);
            for (MobRank r : MobRank.values()) {
                weights.put(r, plugin.getPluginConfig().getRankConfig(r).getWeight());
            }
        }

        double total = 0.0;
        for (double w : weights.values()) {
            total += Math.max(0.0, w);
        }
        if (total <= 0) {
            return MobRank.NORMAL;
        }

        double roll = ThreadLocalRandom.current().nextDouble() * total;
        double cumulative = 0.0;
        for (Map.Entry<MobRank, Double> e : weights.entrySet()) {
            cumulative += Math.max(0.0, e.getValue());
            if (roll <= cumulative) {
                return e.getKey();
            }
        }
        return MobRank.NORMAL;
    }

    public void updateDisplayName(@NotNull LivingEntity entity, int level, @NotNull MobRank rank) {
        PluginConfig config = plugin.getPluginConfig();
        if (!config.isUpdateDisplayName()) {
            return;
        }

        RankConfig rankCfg = config.getRankConfig(rank);
        String format = rank == MobRank.BOSS || rank == MobRank.WORLD_BOSS
                ? config.getBossFormat()
                : config.getDisplayFormat();

        String name = entity.getType().name().toLowerCase(java.util.Locale.ROOT).replace('_', ' ');
        // Capitalize first letter
        if (!name.isEmpty()) {
            name = Character.toUpperCase(name.charAt(0)) + name.substring(1);
        }

        String levelColor = config.getLevelColor(level);

        String result = format
                .replace("{rank}", rank.name())
                .replace("{rank_display}", rankCfg.getDisplay())
                .replace("{name}", rankCfg.getCustomNameColor() + name)
                .replace("{level_color}", levelColor)
                .replace("{level}", String.valueOf(level));

        if (config.isShowHealthInName()) {
            AttributeInstance maxH = entity.getAttribute(Attribute.MAX_HEALTH);
            double max = maxH != null ? maxH.getValue() : entity.getHealth();
            result = result
                    .replace("{health}", String.format("%.0f", entity.getHealth()))
                    .replace("{max_health}", String.format("%.0f", max));
        }

        entity.setCustomName(PluginConfig.color(result));
        entity.setCustomNameVisible(true);
    }
}

