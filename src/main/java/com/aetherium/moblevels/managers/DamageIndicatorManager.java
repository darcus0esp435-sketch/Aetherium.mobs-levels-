package com.aetherium.moblevels.managers;

import com.aetherium.moblevels.AetheriumMobLevels;
import com.aetherium.moblevels.config.PluginConfig;
import com.aetherium.moblevels.data.MobRank;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.entity.Display;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.TextDisplay;
import org.bukkit.util.Transformation;
import org.jetbrains.annotations.NotNull;
import org.joml.AxisAngle4f;
import org.joml.Vector3f;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Spawns floating damage numbers using TextDisplay entities.
 */
public final class DamageIndicatorManager {

    private final AetheriumMobLevels plugin;

    public DamageIndicatorManager(AetheriumMobLevels plugin) {
        this.plugin = plugin;
    }

    /**
     * Spawn a floating damage number above the entity.
     */
    public void spawn(@NotNull LivingEntity target, double damage, boolean critical) {
        PluginConfig config = plugin.getPluginConfig();
        if (!config.isDamageIndicatorsEnabled()) return;
        if (damage < 0.05) return;

        Location base = target.getLocation().add(0, target.getHeight() * 0.85, 0);
        // Small random offset so numbers don't stack perfectly
        double ox = ThreadLocalRandom.current().nextDouble(-0.35, 0.35);
        double oz = ThreadLocalRandom.current().nextDouble(-0.35, 0.35);
        Location loc = base.add(ox, 0.1, oz);

        Integer level = plugin.getLevelManager().getLevel(target);
        MobRank rank = plugin.getLevelManager().getRank(target);

        String format = critical ? config.getDamageIndicatorCritFormat() : config.getDamageIndicatorFormat();
        String text = format
                .replace("{damage}", formatDamage(damage))
                .replace("{level}", level != null ? String.valueOf(level) : "?");

        // Color by rank / critical
        String colorCode = resolveColor(config, rank, critical);
        text = colorCode + text;

        Component component = LegacyComponentSerializer.legacyAmpersand().deserialize(text);

        TextDisplay display = target.getWorld().spawn(loc, TextDisplay.class, td -> {
            td.text(component);
            td.setBillboard(Display.Billboard.CENTER);
            td.setSeeThrough(false);
            td.setDefaultBackground(false);
            td.setBackgroundColor(Color.fromARGB(0, 0, 0, 0));
            td.setShadowed(true);
            td.setAlignment(TextDisplay.TextAlignment.CENTER);
            td.setViewRange(0.6f); // ~48 blocks approx depending on client
            td.setPersistent(false);

            // Start slightly scaled
            float scale = critical ? 1.35f : 1.1f;
            td.setTransformation(new Transformation(
                    new Vector3f(0, 0, 0),
                    new AxisAngle4f(),
                    new Vector3f(scale, scale, scale),
                    new AxisAngle4f()
            ));
        });

        // Animate upward and despawn
        int lifetime = config.getDamageIndicatorLifetimeTicks();
        final int[] tick = {0};
        plugin.getServer().getScheduler().runTaskTimer(plugin, task -> {
            if (!display.isValid() || tick[0] >= lifetime) {
                if (display.isValid()) display.remove();
                task.cancel();
                return;
            }
            // Float up
            Location current = display.getLocation();
            display.teleport(current.add(0, 0.04, 0));

            // Fade scale slightly near the end
            if (tick[0] > lifetime * 0.6) {
                float progress = (float) (tick[0] - lifetime * 0.6) / (float) (lifetime * 0.4);
                float s = (critical ? 1.35f : 1.1f) * (1.0f - progress * 0.5f);
                display.setTransformation(new Transformation(
                        new Vector3f(0, 0, 0),
                        new AxisAngle4f(),
                        new Vector3f(s, s, s),
                        new AxisAngle4f()
                ));
            }
            tick[0]++;
        }, 1L, 1L);
    }

    private String formatDamage(double damage) {
        if (damage >= 10) {
            return String.format("%.0f", damage);
        }
        return String.format("%.1f", damage);
    }

    private String resolveColor(PluginConfig config, MobRank rank, boolean critical) {
        if (critical) {
            return config.getDamageIndicatorCritColor();
        }
        if (rank == null) {
            return config.getDamageIndicatorColor();
        }
        return switch (rank) {
            case WORLD_BOSS -> config.getDamageColorWorldBoss();
            case BOSS -> config.getDamageColorBoss();
            case CHAMPION -> config.getDamageColorChampion();
            case ELITE -> config.getDamageColorElite();
            default -> config.getDamageIndicatorColor();
        };
    }
}
