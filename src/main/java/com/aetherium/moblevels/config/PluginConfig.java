package com.aetherium.moblevels.config;

import com.aetherium.moblevels.AetheriumMobLevels;
import com.aetherium.moblevels.data.MobRank;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.EntityType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.logging.Level;

/**
 * Loads and holds all plugin configuration.
 */
public final class PluginConfig {

    private final AetheriumMobLevels plugin;

    private boolean debug;
    private int defaultMinLevel;
    private int defaultMaxLevel;
    private boolean assignToPluginSpawned;
    private boolean assignToSpawnEggs;
    private boolean assignToCommands;
    private boolean assignToBred;
    private boolean updateDisplayName;
    private int nameVisibilityDistance;

    private double healthPerLevel;
    private double damagePerLevel;
    private double defensePerLevel;
    private double speedPerLevel;
    private double xpPerLevel;

    private String displayFormat;
    private String bossFormat;
    private boolean showHealthInName;

    // Visuals - Boss bars
    private boolean bossBarEnabled;
    private String bossBarFormat;
    private long bossBarTimeoutMs;
    private Set<MobRank> bossBarRanks = EnumSet.noneOf(MobRank.class);

    // Visuals - Damage indicators
    private boolean damageIndicatorsEnabled;
    private String damageIndicatorFormat;
    private String damageIndicatorCritFormat;
    private String damageIndicatorColor;
    private String damageIndicatorCritColor;
    private String damageColorElite;
    private String damageColorChampion;
    private String damageColorBoss;
    private String damageColorWorldBoss;
    private int damageIndicatorLifetimeTicks;

    // Visuals - Particles
    private boolean particlesEnabled;
    private Set<MobRank> particleRanks = EnumSet.noneOf(MobRank.class);

    // Level color thresholds for name tags
    private String levelColorLow;
    private String levelColorMid;
    private String levelColorHigh;
    private String levelColorExtreme;
    private int levelThresholdMid;
    private int levelThresholdHigh;
    private int levelThresholdExtreme;

    private final Map<MobRank, RankConfig> ranks = new EnumMap<>(MobRank.class);
    private final Map<EntityType, SpeciesConfig> species = new EnumMap<>(EntityType.class);
    private final Map<String, String> messages = new java.util.HashMap<>();

    public PluginConfig(AetheriumMobLevels plugin) {
        this.plugin = plugin;
    }

    public void load() {
        var cfg = plugin.getConfig();

        // Settings
        debug = cfg.getBoolean("settings.debug", false);
        defaultMinLevel = cfg.getInt("settings.default-min-level", 1);
        defaultMaxLevel = cfg.getInt("settings.default-max-level", 30);
        assignToPluginSpawned = cfg.getBoolean("settings.assign-to-plugin-spawned", true);
        assignToSpawnEggs = cfg.getBoolean("settings.assign-to-spawn-eggs", true);
        assignToCommands = cfg.getBoolean("settings.assign-to-commands", true);
        assignToBred = cfg.getBoolean("settings.assign-to-bred", false);
        updateDisplayName = cfg.getBoolean("settings.update-display-name", true);
        nameVisibilityDistance = cfg.getInt("settings.name-visibility-distance", 32);

        // Scaling
        healthPerLevel = cfg.getDouble("scaling.health-per-level", 0.08);
        damagePerLevel = cfg.getDouble("scaling.damage-per-level", 0.05);
        defensePerLevel = cfg.getDouble("scaling.defense-per-level", 0.03);
        speedPerLevel = cfg.getDouble("scaling.speed-per-level", 0.005);
        xpPerLevel = cfg.getDouble("scaling.xp-per-level", 0.10);

        // Display
        displayFormat = cfg.getString("display.format", "{rank_display} {name} {level_color}[Nivel {level}]");
        bossFormat = cfg.getString("display.boss-format", "{rank_display} &l{name} {level_color}&l[Nivel {level}]");
        showHealthInName = cfg.getBoolean("display.show-health-in-name", false);

        // Level colors
        levelColorLow = cfg.getString("display.level-colors.low", "&a");
        levelColorMid = cfg.getString("display.level-colors.mid", "&e");
        levelColorHigh = cfg.getString("display.level-colors.high", "&6");
        levelColorExtreme = cfg.getString("display.level-colors.extreme", "&c&l");
        levelThresholdMid = cfg.getInt("display.level-colors.threshold-mid", 25);
        levelThresholdHigh = cfg.getInt("display.level-colors.threshold-high", 50);
        levelThresholdExtreme = cfg.getInt("display.level-colors.threshold-extreme", 80);

        // Boss bars
        bossBarEnabled = cfg.getBoolean("visuals.boss-bar.enabled", true);
        bossBarFormat = cfg.getString("visuals.boss-bar.format",
                "{rank_display} {name} {level_color}Lv.{level} &f{health}&7/&f{max_health}");
        bossBarTimeoutMs = cfg.getLong("visuals.boss-bar.timeout-seconds", 8) * 1000L;
        bossBarRanks = parseRankSet(cfg.getStringList("visuals.boss-bar.ranks"),
                EnumSet.of(MobRank.ELITE, MobRank.CHAMPION, MobRank.BOSS, MobRank.WORLD_BOSS));

        // Damage indicators
        damageIndicatorsEnabled = cfg.getBoolean("visuals.damage-indicators.enabled", true);
        damageIndicatorFormat = cfg.getString("visuals.damage-indicators.format", "-{damage}");
        damageIndicatorCritFormat = cfg.getString("visuals.damage-indicators.crit-format", "&l-{damage}!");
        damageIndicatorColor = cfg.getString("visuals.damage-indicators.color", "&f");
        damageIndicatorCritColor = cfg.getString("visuals.damage-indicators.crit-color", "&c&l");
        damageColorElite = cfg.getString("visuals.damage-indicators.color-elite", "&a");
        damageColorChampion = cfg.getString("visuals.damage-indicators.color-champion", "&b");
        damageColorBoss = cfg.getString("visuals.damage-indicators.color-boss", "&6");
        damageColorWorldBoss = cfg.getString("visuals.damage-indicators.color-world-boss", "&c");
        damageIndicatorLifetimeTicks = cfg.getInt("visuals.damage-indicators.lifetime-ticks", 25);

        // Particles
        particlesEnabled = cfg.getBoolean("visuals.particles.enabled", true);
        particleRanks = parseRankSet(cfg.getStringList("visuals.particles.ranks"),
                EnumSet.of(MobRank.ELITE, MobRank.CHAMPION, MobRank.BOSS, MobRank.WORLD_BOSS));

        // Ranks
        ranks.clear();
        ConfigurationSection ranksSec = cfg.getConfigurationSection("ranks");
        if (ranksSec != null) {
            for (String key : ranksSec.getKeys(false)) {
                MobRank rank = MobRank.fromString(key);
                if (rank == null) {
                    plugin.getLogger().warning("Unknown rank in config: " + key);
                    continue;
                }
                ConfigurationSection r = ranksSec.getConfigurationSection(key);
                if (r == null) continue;
                ranks.put(rank, new RankConfig(
                        r.getString("display", "&7[" + rank.name() + "]"),
                        r.getDouble("health-multiplier", 1.0),
                        r.getDouble("damage-multiplier", 1.0),
                        r.getDouble("defense-multiplier", 1.0),
                        r.getDouble("speed-multiplier", 1.0),
                        r.getDouble("xp-multiplier", 1.0),
                        r.getDouble("weight", 1.0),
                        r.getBoolean("glow", false),
                        r.getString("custom-name-color", "&f")
                ));
            }
        }
        for (MobRank rank : MobRank.values()) {
            ranks.putIfAbsent(rank, new RankConfig(
                    "&7[" + rank.name() + "]",
                    1.0, 1.0, 1.0, 1.0, 1.0, 1.0, false, "&f"
            ));
        }

        // Species
        species.clear();
        ConfigurationSection mobsSec = cfg.getConfigurationSection("mobs");
        if (mobsSec != null) {
            for (String key : mobsSec.getKeys(false)) {
                EntityType type;
                try {
                    type = EntityType.valueOf(key.toUpperCase(Locale.ROOT));
                } catch (IllegalArgumentException e) {
                    plugin.getLogger().log(Level.WARNING, "Unknown EntityType in config: " + key);
                    continue;
                }
                ConfigurationSection s = mobsSec.getConfigurationSection(key);
                if (s == null) continue;

                Integer fixed = s.contains("fixed-level") ? s.getInt("fixed-level") : null;

                Map<MobRank, Double> customWeights = null;
                ConfigurationSection rw = s.getConfigurationSection("rank-weights");
                if (rw != null) {
                    customWeights = new EnumMap<>(MobRank.class);
                    for (String rk : rw.getKeys(false)) {
                        MobRank r = MobRank.fromString(rk);
                        if (r != null) {
                            customWeights.put(r, rw.getDouble(rk));
                        }
                    }
                }

                species.put(type, new SpeciesConfig(
                        s.getBoolean("enabled", true),
                        s.getInt("min-level", defaultMinLevel),
                        s.getInt("max-level", defaultMaxLevel),
                        fixed,
                        customWeights
                ));
            }
        }

        // Messages
        messages.clear();
        ConfigurationSection msgSec = cfg.getConfigurationSection("messages");
        if (msgSec != null) {
            for (String key : msgSec.getKeys(false)) {
                messages.put(key, msgSec.getString(key, ""));
            }
        }
    }

    private Set<MobRank> parseRankSet(java.util.List<String> list, Set<MobRank> defaults) {
        if (list == null || list.isEmpty()) {
            return EnumSet.copyOf(defaults);
        }
        Set<MobRank> set = EnumSet.noneOf(MobRank.class);
        for (String s : list) {
            MobRank r = MobRank.fromString(s);
            if (r != null) set.add(r);
        }
        return set.isEmpty() ? EnumSet.copyOf(defaults) : set;
    }

    /**
     * Returns the color code for a given level based on thresholds.
     */
    @NotNull
    public String getLevelColor(int level) {
        if (level >= levelThresholdExtreme) return levelColorExtreme;
        if (level >= levelThresholdHigh) return levelColorHigh;
        if (level >= levelThresholdMid) return levelColorMid;
        return levelColorLow;
    }

    // --- Getters ---

    public boolean isDebug() { return debug; }
    public int getDefaultMinLevel() { return defaultMinLevel; }
    public int getDefaultMaxLevel() { return defaultMaxLevel; }
    public boolean isAssignToPluginSpawned() { return assignToPluginSpawned; }
    public boolean isAssignToSpawnEggs() { return assignToSpawnEggs; }
    public boolean isAssignToCommands() { return assignToCommands; }
    public boolean isAssignToBred() { return assignToBred; }
    public boolean isUpdateDisplayName() { return updateDisplayName; }
    public int getNameVisibilityDistance() { return nameVisibilityDistance; }
    public double getHealthPerLevel() { return healthPerLevel; }
    public double getDamagePerLevel() { return damagePerLevel; }
    public double getDefensePerLevel() { return defensePerLevel; }
    public double getSpeedPerLevel() { return speedPerLevel; }
    public double getXpPerLevel() { return xpPerLevel; }

    @NotNull public String getDisplayFormat() { return displayFormat; }
    @NotNull public String getBossFormat() { return bossFormat; }
    public boolean isShowHealthInName() { return showHealthInName; }

    public boolean isBossBarEnabled() { return bossBarEnabled; }
    @NotNull public String getBossBarFormat() { return bossBarFormat; }
    public long getBossBarTimeoutMs() { return bossBarTimeoutMs; }
    @NotNull public Set<MobRank> getBossBarRanks() { return bossBarRanks; }

    public boolean isDamageIndicatorsEnabled() { return damageIndicatorsEnabled; }
    @NotNull public String getDamageIndicatorFormat() { return damageIndicatorFormat; }
    @NotNull public String getDamageIndicatorCritFormat() { return damageIndicatorCritFormat; }
    @NotNull public String getDamageIndicatorColor() { return damageIndicatorColor; }
    @NotNull public String getDamageIndicatorCritColor() { return damageIndicatorCritColor; }
    @NotNull public String getDamageColorElite() { return damageColorElite; }
    @NotNull public String getDamageColorChampion() { return damageColorChampion; }
    @NotNull public String getDamageColorBoss() { return damageColorBoss; }
    @NotNull public String getDamageColorWorldBoss() { return damageColorWorldBoss; }
    public int getDamageIndicatorLifetimeTicks() { return damageIndicatorLifetimeTicks; }

    public boolean isParticlesEnabled() { return particlesEnabled; }
    @NotNull public Set<MobRank> getParticleRanks() { return particleRanks; }

    @NotNull
    public RankConfig getRankConfig(@NotNull MobRank rank) {
        return ranks.getOrDefault(rank, ranks.get(MobRank.NORMAL));
    }

    @NotNull
    public Map<MobRank, RankConfig> getAllRanks() {
        return Collections.unmodifiableMap(ranks);
    }

    @Nullable
    public SpeciesConfig getSpeciesConfig(@NotNull EntityType type) {
        return species.get(type);
    }

    @NotNull
    public SpeciesConfig getSpeciesConfigOrDefault(@NotNull EntityType type) {
        SpeciesConfig sc = species.get(type);
        if (sc != null) return sc;
        return new SpeciesConfig(true, defaultMinLevel, defaultMaxLevel, null, null);
    }

    @NotNull
    public String getMessage(@NotNull String key) {
        return messages.getOrDefault(key, "");
    }

    @NotNull
    public String getPrefixedMessage(@NotNull String key) {
        return color(getMessage("prefix") + getMessage(key));
    }

    public static String color(@NotNull String input) {
        return org.bukkit.ChatColor.translateAlternateColorCodes('&', input);
    }
}
