package com.aetherium.moblevels.api;

import com.aetherium.moblevels.AetheriumMobLevels;
import com.aetherium.moblevels.data.MobProfile;
import com.aetherium.moblevels.data.MobRank;
import com.aetherium.moblevels.managers.LevelManager;
import com.aetherium.moblevels.managers.StatManager;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Public API for other plugins (especially AETHERIUM Solo Leveling).
 * <p>
 * Obtain via:
 * <pre>
 * AetheriumMobLevels plugin = (AetheriumMobLevels) Bukkit.getPluginManager().getPlugin("AETHERIUM-MOB-LEVELS");
 * if (plugin != null) {
 *     MobLevelAPI api = plugin.getAPI();
 * }
 * </pre>
 * Or use the static helper {@link #get()}.
 * <p>
 * This API only exposes information and controlled mutation of levels/ranks.
 * It does NOT handle drops, gems or rewards — those belong to Solo Leveling.
 */
public final class MobLevelAPI {

    private final AetheriumMobLevels plugin;

    public MobLevelAPI(AetheriumMobLevels plugin) {
        this.plugin = plugin;
    }

    /**
     * Convenience accessor when the plugin is already loaded.
     */
    @Nullable
    public static MobLevelAPI get() {
        AetheriumMobLevels p = AetheriumMobLevels.getInstance();
        return p != null ? p.getAPI() : null;
    }

    /**
     * Whether the given entity has a level assigned by this plugin.
     */
    public boolean hasLevel(@NotNull LivingEntity entity) {
        return plugin.getLevelManager().hasLevel(entity);
    }

    /**
     * Current level of the mob, or null if not leveled.
     */
    @Nullable
    public Integer getLevel(@NotNull LivingEntity entity) {
        return plugin.getLevelManager().getLevel(entity);
    }

    /**
     * Current rank of the mob, or null if not leveled.
     */
    @Nullable
    public MobRank getRank(@NotNull LivingEntity entity) {
        return plugin.getLevelManager().getRank(entity);
    }

    /**
     * Full profile snapshot, or null if not leveled.
     */
    @Nullable
    public MobProfile getProfile(@NotNull LivingEntity entity) {
        return plugin.getLevelManager().getProfile(entity);
    }

    /**
     * Entity type of the mob.
     */
    @NotNull
    public EntityType getSpecies(@NotNull LivingEntity entity) {
        return entity.getType();
    }

    /**
     * Whether the mob is considered a boss (BOSS or WORLD_BOSS rank).
     */
    public boolean isBoss(@NotNull LivingEntity entity) {
        MobRank rank = getRank(entity);
        return rank == MobRank.BOSS || rank == MobRank.WORLD_BOSS;
    }

    /**
     * Whether the mob is a special/fixed-level or high-rank creature.
     */
    public boolean isSpecial(@NotNull LivingEntity entity) {
        MobProfile profile = getProfile(entity);
        return profile != null && profile.isSpecial();
    }

    /**
     * XP multiplier that should be applied by reward systems
     * (for use by AETHERIUM Solo Leveling or similar).
     */
    public double getXpMultiplier(@NotNull LivingEntity entity) {
        Integer level = getLevel(entity);
        MobRank rank = getRank(entity);
        if (level == null || rank == null) {
            return 1.0;
        }
        return plugin.getStatManager().getXpMultiplier(level, rank);
    }

    /**
     * Manually set level and rank of a living entity.
     * Useful for custom spawns or admin tools.
     */
    public void setLevelAndRank(@NotNull LivingEntity entity, int level, @NotNull MobRank rank) {
        plugin.getLevelManager().setLevelAndRank(entity, level, rank);
    }

    /**
     * Force assignment of a level using the normal rules (if not already assigned).
     *
     * @return true if a level was newly assigned
     */
    public boolean assignLevel(@NotNull LivingEntity entity) {
        return plugin.getLevelManager().tryAssignLevel(entity);
    }

    // Expose managers only for advanced use (same plugin package / trusted callers)
    @NotNull
    public LevelManager getLevelManager() {
        return plugin.getLevelManager();
    }

    @NotNull
    public StatManager getStatManager() {
        return plugin.getStatManager();
    }
}
