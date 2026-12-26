package com.aetherium.moblevels;

import com.aetherium.moblevels.achievements.AchievementManager;
import com.aetherium.moblevels.api.MobLevelAPI;
import com.aetherium.moblevels.commands.AMLCommand;
import com.aetherium.moblevels.config.PluginConfig;
import com.aetherium.moblevels.listeners.CombatListener;
import com.aetherium.moblevels.listeners.EntityListener;
import com.aetherium.moblevels.listeners.PlayerListener;
import com.aetherium.moblevels.integration.AetheriumCreatureHook;
import com.aetherium.moblevels.managers.BossBarManager;
import com.aetherium.moblevels.managers.DamageIndicatorManager;
import com.aetherium.moblevels.managers.LevelManager;
import com.aetherium.moblevels.managers.StatManager;
import com.aetherium.moblevels.managers.VisualEffectsManager;
import com.aetherium.moblevels.util.Keys;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Main entry point for AETHERIUM-MOB-LEVELS.
 */
public final class AetheriumMobLevels extends JavaPlugin {

    private static AetheriumMobLevels instance;
    private PluginConfig pluginConfig;
    private LevelManager levelManager;
    private StatManager statManager;
    private BossBarManager bossBarManager;
    private DamageIndicatorManager damageIndicatorManager;
    private VisualEffectsManager visualEffectsManager;
    private AchievementManager achievementManager;
    private MobLevelAPI api;
    private AetheriumCreatureHook creatureHook;

    @Override
    public void onEnable() {
        instance = this;

        Keys.init(this);

        saveDefaultConfig();
        this.pluginConfig = new PluginConfig(this);
        this.pluginConfig.load();
        this.creatureHook = new AetheriumCreatureHook(getConfig());

        this.levelManager = new LevelManager(this);
        this.statManager = new StatManager(this);
        this.bossBarManager = new BossBarManager(this);
        this.damageIndicatorManager = new DamageIndicatorManager(this);
        this.visualEffectsManager = new VisualEffectsManager(this);
        this.achievementManager = new AchievementManager(this);
        this.achievementManager.load();

        this.api = new MobLevelAPI(this);

        Bukkit.getPluginManager().registerEvents(new EntityListener(this), this);
        Bukkit.getPluginManager().registerEvents(new CombatListener(this), this);
        Bukkit.getPluginManager().registerEvents(new PlayerListener(this), this);

        AMLCommand command = new AMLCommand(this);
        var cmd = getCommand("aml");
        if (cmd != null) {
            cmd.setExecutor(command);
            cmd.setTabCompleter(command);
        }

        this.bossBarManager.start();
        this.visualEffectsManager.start();

        // Autosave player data every 5 minutes
        Bukkit.getScheduler().runTaskTimerAsynchronously(this,
                () -> achievementManager.saveAll(), 20L * 60 * 5, 20L * 60 * 5);

        getLogger().info("AETHERIUM-MOB-LEVELS v" + getPluginMeta().getVersion() + " enabled.");
    }

    @Override
    public void onDisable() {
        if (bossBarManager != null) bossBarManager.stop();
        if (visualEffectsManager != null) visualEffectsManager.stop();
        if (achievementManager != null) achievementManager.saveAll();
        getLogger().info("AETHERIUM-MOB-LEVELS disabled.");
        instance = null;
    }

    public void reload() {
        reloadConfig();
        this.pluginConfig.load();
        this.achievementManager.load();
        getLogger().info("Configuration reloaded.");
    }

    public static AetheriumMobLevels getInstance() {
        return instance;
    }

    public PluginConfig getPluginConfig() {
        return pluginConfig;
    }

    public LevelManager getLevelManager() {
        return levelManager;
    }

    public StatManager getStatManager() {
        return statManager;
    }

    public BossBarManager getBossBarManager() {
        return bossBarManager;
    }

    public DamageIndicatorManager getDamageIndicatorManager() {
        return damageIndicatorManager;
    }

    public VisualEffectsManager getVisualEffectsManager() {
        return visualEffectsManager;
    }

    public AchievementManager getAchievementManager() {
        return achievementManager;
    }

    public MobLevelAPI getAPI() {
        return api;
    }

    public AetheriumCreatureHook getCreatureHook() {
        return creatureHook;
    }
}
