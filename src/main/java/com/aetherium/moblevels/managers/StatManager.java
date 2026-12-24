package com.aetherium.moblevels.managers;

import com.aetherium.moblevels.AetheriumMobLevels;
import com.aetherium.moblevels.config.PluginConfig;
import com.aetherium.moblevels.config.RankConfig;
import com.aetherium.moblevels.data.MobRank;
import com.aetherium.moblevels.util.Keys;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.LivingEntity;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNull;

/**
 * Applies level + rank scaled attributes.
 * Always starts from stored original base values to avoid stacking.
 */
public final class StatManager {

    private final AetheriumMobLevels plugin;

    public StatManager(AetheriumMobLevels plugin) {
        this.plugin = plugin;
    }

    public void applyStats(@NotNull LivingEntity entity, int level, @NotNull MobRank rank) {
        PluginConfig config = plugin.getPluginConfig();
        RankConfig rankCfg = config.getRankConfig(rank);
        PersistentDataContainer pdc = entity.getPersistentDataContainer();

        double levelFactor = Math.max(0, level - 1);

        // Health
        Double origHealth = pdc.get(Keys.ORIGINAL_MAX_HEALTH, PersistentDataType.DOUBLE);
        AttributeInstance maxHealth = entity.getAttribute(Attribute.MAX_HEALTH);
        if (maxHealth != null && origHealth != null) {
            double scaled = origHealth
                    * (1.0 + levelFactor * config.getHealthPerLevel())
                    * rankCfg.getHealthMultiplier();
            // Paper/Minecraft hard limit is around 1024 for some versions; clamp reasonably
            scaled = Math.min(scaled, 2048.0);
            maxHealth.setBaseValue(scaled);
            // Heal to new max if current is higher or on first assign
            if (entity.getHealth() > scaled || entity.getHealth() <= 0) {
                entity.setHealth(scaled);
            } else {
                // Keep relative health percentage roughly
                entity.setHealth(Math.min(entity.getHealth(), scaled));
            }
        }

        // Attack damage
        Double origDamage = pdc.get(Keys.ORIGINAL_DAMAGE, PersistentDataType.DOUBLE);
        AttributeInstance damage = entity.getAttribute(Attribute.ATTACK_DAMAGE);
        if (damage != null && origDamage != null) {
            double scaled = origDamage
                    * (1.0 + levelFactor * config.getDamagePerLevel())
                    * rankCfg.getDamageMultiplier();
            damage.setBaseValue(Math.max(0.1, scaled));
        }

        // Armor (defense)
        Double origArmor = pdc.get(Keys.ORIGINAL_ARMOR, PersistentDataType.DOUBLE);
        AttributeInstance armor = entity.getAttribute(Attribute.ARMOR);
        if (armor != null && origArmor != null) {
            double scaled = origArmor
                    * (1.0 + levelFactor * config.getDefensePerLevel())
                    * rankCfg.getDefenseMultiplier();
            armor.setBaseValue(Math.max(0.0, scaled));
        }

        // Armor toughness
        Double origTough = pdc.get(Keys.ORIGINAL_TOUGHNESS, PersistentDataType.DOUBLE);
        AttributeInstance toughness = entity.getAttribute(Attribute.ARMOR_TOUGHNESS);
        if (toughness != null && origTough != null) {
            double scaled = origTough
                    * (1.0 + levelFactor * config.getDefensePerLevel())
                    * rankCfg.getDefenseMultiplier();
            toughness.setBaseValue(Math.max(0.0, scaled));
        }

        // Movement speed
        Double origSpeed = pdc.get(Keys.ORIGINAL_SPEED, PersistentDataType.DOUBLE);
        AttributeInstance speed = entity.getAttribute(Attribute.MOVEMENT_SPEED);
        if (speed != null && origSpeed != null) {
            double scaled = origSpeed
                    * (1.0 + levelFactor * config.getSpeedPerLevel())
                    * rankCfg.getSpeedMultiplier();
            // Keep speed within reasonable bounds
            scaled = Math.min(scaled, 0.5);
            speed.setBaseValue(Math.max(0.01, scaled));
        }
    }

    /**
     * Calculates the XP multiplier for a given level and rank.
     * Other plugins (Solo Leveling) can use this via the API.
     */
    public double getXpMultiplier(int level, @NotNull MobRank rank) {
        PluginConfig config = plugin.getPluginConfig();
        RankConfig rankCfg = config.getRankConfig(rank);
        double levelFactor = Math.max(0, level - 1);
        return (1.0 + levelFactor * config.getXpPerLevel()) * rankCfg.getXpMultiplier();
    }
}
