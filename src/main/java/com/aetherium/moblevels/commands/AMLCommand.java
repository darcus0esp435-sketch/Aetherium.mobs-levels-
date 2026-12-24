package com.aetherium.moblevels.commands;

import com.aetherium.moblevels.AetheriumMobLevels;
import com.aetherium.moblevels.achievements.Achievement;
import com.aetherium.moblevels.achievements.PlayerStats;
import com.aetherium.moblevels.config.PluginConfig;
import com.aetherium.moblevels.data.MobRank;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * /aml command.
 */
public final class AMLCommand implements CommandExecutor, TabCompleter {

    private final AetheriumMobLevels plugin;

    public AMLCommand(AetheriumMobLevels plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command,
                             @NotNull String label, @NotNull String[] args) {
        PluginConfig config = plugin.getPluginConfig();

        if (args.length == 0) {
            sender.sendMessage(PluginConfig.color(config.getMessage("prefix")
                    + "&e/aml reload &7| &e/aml check &7| &e/aml setlevel <n> &7| &e/aml setrank <rank> &7| &e/aml logros &7| &e/aml stats"));
            return true;
        }

        String sub = args[0].toLowerCase(Locale.ROOT);

        switch (sub) {
            case "top" -> handleTop(sender, args);
            case "reload" -> {
                if (!sender.hasPermission("aetherium.moblevels.admin")) {
                    sender.sendMessage(config.getPrefixedMessage("no-permission"));
                    return true;
                }
                plugin.reload();
                sender.sendMessage(config.getPrefixedMessage("reload-success"));
            }
            case "check", "info" -> handleCheck(sender, config);
            case "setlevel" -> handleSetLevel(sender, config, args);
            case "setrank" -> handleSetRank(sender, config, args);
            case "logros", "achievements", "ach" -> handleAchievements(sender, config);
            case "stats", "estadisticas" -> handleStats(sender, config);
            default -> sender.sendMessage(PluginConfig.color(config.getMessage("prefix")
                    + "&e/aml reload &7| &e/aml check &7| &e/aml setlevel <n> &7| &e/aml setrank <rank> &7| &e/aml logros &7| &e/aml stats"));
        }
        return true;
    }


    private void handleTop(CommandSender sender, String[] args) {
        if (!sender.hasPermission("aetherium.moblevels.top")
                && !sender.hasPermission("aetherium.moblevels.admin")) {
            sender.sendMessage(PluginConfig.color("&cNo tienes permiso."));
            return;
        }
        String mode = args.length >= 2 ? args[1].toLowerCase(Locale.ROOT) : "damage";
        boolean kills = mode.equals("kills") || mode.equals("kill");
        if (!kills && !mode.equals("damage") && !mode.equals("dmg")) {
            sender.sendMessage(PluginConfig.color("&cUso: /aml top [damage|kills]"));
            return;
        }
        List<PlayerStats> top = kills
                ? plugin.getAchievementManager().getTopByTotalKills(10)
                : plugin.getAchievementManager().getTopByTotalDamage(10);
        sender.sendMessage(PluginConfig.color("&6&l━━ Top 10 " + (kills ? "Kills" : "Daño") + " ━━"));
        if (top.isEmpty()) {
            sender.sendMessage(PluginConfig.color("&7Todavía no hay estadísticas registradas."));
            return;
        }
        int position = 1;
        for (PlayerStats stats : top) {
            String name = org.bukkit.Bukkit.getOfflinePlayer(stats.getUuid()).getName();
            if (name == null) name = stats.getUuid().toString().substring(0, 8);
            String value = kills ? String.valueOf(stats.getTotalKills()) : formatNumber(stats.getTotalDamage());
            sender.sendMessage(PluginConfig.color("&e#" + position++ + " &f" + name + " &7— &a" + value));
        }
    }

    private void handleCheck(CommandSender sender, PluginConfig config) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(config.getPrefixedMessage("player-only"));
            return;
        }
        if (!sender.hasPermission("aetherium.moblevels.check")
                && !sender.hasPermission("aetherium.moblevels.admin")) {
            sender.sendMessage(config.getPrefixedMessage("no-permission"));
            return;
        }
        LivingEntity target = getTargetMob(player);
        if (target == null) {
            sender.sendMessage(config.getPrefixedMessage("mob-not-found"));
            return;
        }
        Integer level = plugin.getLevelManager().getLevel(target);
        MobRank rank = plugin.getLevelManager().getRank(target);
        String msg = config.getMessage("info")
                .replace("{level}", level != null ? level.toString() : "N/A")
                .replace("{rank}", rank != null ? rank.name() : "N/A")
                .replace("{type}", target.getType().name());
        sender.sendMessage(PluginConfig.color(config.getMessage("prefix") + msg));
    }

    private void handleSetLevel(CommandSender sender, PluginConfig config, String[] args) {
        if (!sender.hasPermission("aetherium.moblevels.admin")) {
            sender.sendMessage(config.getPrefixedMessage("no-permission"));
            return;
        }
        if (!(sender instanceof Player player)) {
            sender.sendMessage(config.getPrefixedMessage("player-only"));
            return;
        }
        if (args.length < 2) {
            sender.sendMessage(PluginConfig.color(config.getMessage("prefix") + "&cUso: /aml setlevel <nivel>"));
            return;
        }
        int level;
        try {
            level = Integer.parseInt(args[1]);
        } catch (NumberFormatException e) {
            sender.sendMessage(config.getPrefixedMessage("invalid-level"));
            return;
        }
        if (level < 1 || level > 1000) {
            sender.sendMessage(config.getPrefixedMessage("invalid-level"));
            return;
        }
        LivingEntity target = getTargetMob(player);
        if (target == null) {
            sender.sendMessage(config.getPrefixedMessage("mob-not-found"));
            return;
        }
        MobRank currentRank = plugin.getLevelManager().getRank(target);
        if (currentRank == null) currentRank = MobRank.NORMAL;
        plugin.getLevelManager().setLevelAndRank(target, level, currentRank);
        String msg = config.getMessage("level-set").replace("{level}", String.valueOf(level));
        sender.sendMessage(PluginConfig.color(config.getMessage("prefix") + msg));
    }

    private void handleSetRank(CommandSender sender, PluginConfig config, String[] args) {
        if (!sender.hasPermission("aetherium.moblevels.admin")) {
            sender.sendMessage(config.getPrefixedMessage("no-permission"));
            return;
        }
        if (!(sender instanceof Player player)) {
            sender.sendMessage(config.getPrefixedMessage("player-only"));
            return;
        }
        if (args.length < 2) {
            sender.sendMessage(PluginConfig.color(config.getMessage("prefix") + "&cUso: /aml setrank <rank>"));
            return;
        }
        MobRank rank = MobRank.fromString(args[1]);
        if (rank == null) {
            sender.sendMessage(config.getPrefixedMessage("invalid-rank"));
            return;
        }
        LivingEntity target = getTargetMob(player);
        if (target == null) {
            sender.sendMessage(config.getPrefixedMessage("mob-not-found"));
            return;
        }
        Integer currentLevel = plugin.getLevelManager().getLevel(target);
        if (currentLevel == null) currentLevel = 1;
        plugin.getLevelManager().setLevelAndRank(target, currentLevel, rank);
        String msg = config.getMessage("rank-set").replace("{rank}", rank.name());
        sender.sendMessage(PluginConfig.color(config.getMessage("prefix") + msg));
    }

    private void handleAchievements(CommandSender sender, PluginConfig config) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(config.getPrefixedMessage("player-only"));
            return;
        }
        if (!plugin.getAchievementManager().isEnabled()) {
            sender.sendMessage(PluginConfig.color(config.getMessage("prefix") + "&cEl sistema de logros está desactivado."));
            return;
        }

        PlayerStats stats = plugin.getAchievementManager().getStats(player);
        sender.sendMessage(PluginConfig.color("&8&m----------&r &6Logros AETHERIUM &8&m----------"));

        int unlocked = 0;
        int total = 0;
        for (Achievement a : plugin.getAchievementManager().getAll()) {
            total++;
            boolean done = stats.isUnlocked(a.getId());
            if (done) unlocked++;

            double current = plugin.getAchievementManager().getCurrentValue(stats, a);
            double progress = Math.min(1.0, plugin.getAchievementManager().getProgress(stats, a));
            int pct = (int) (progress * 100);

            String status = done ? "&a✔" : "&7✘";
            String line = status + " &f" + a.getName()
                    + " &8- &7" + formatNumber(current) + "&8/&7" + formatNumber(a.getTarget())
                    + " &8(&e" + pct + "%&8)";
            sender.sendMessage(PluginConfig.color(line));
            if (!a.getDescription().isEmpty()) {
                sender.sendMessage(PluginConfig.color("   &8" + a.getDescription()));
            }
        }
        sender.sendMessage(PluginConfig.color("&8&m----------&r &e" + unlocked + "&7/&e" + total + " desbloqueados &8&m----------"));
    }

    private void handleStats(CommandSender sender, PluginConfig config) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(config.getPrefixedMessage("player-only"));
            return;
        }
        PlayerStats stats = plugin.getAchievementManager().getStats(player);
        sender.sendMessage(PluginConfig.color("&8&m----------&r &6Estadísticas de daño &8&m----------"));
        sender.sendMessage(PluginConfig.color("&7Daño total: &e" + formatNumber(stats.getTotalDamage())));
        sender.sendMessage(PluginConfig.color("&7Golpe más fuerte: &e" + formatNumber(stats.getHighestHit())));
        sender.sendMessage(PluginConfig.color("&7Kills totales: &e" + stats.getTotalKills()));
        sender.sendMessage(PluginConfig.color("&7Por rango:"));
        for (MobRank rank : MobRank.values()) {
            double dmg = stats.getDamageByRank(rank);
            int kills = stats.getKillsByRank(rank);
            if (dmg > 0 || kills > 0) {
                sender.sendMessage(PluginConfig.color("  &8• &f" + rank.name()
                        + " &7daño: &e" + formatNumber(dmg)
                        + " &7kills: &e" + kills));
            }
        }
        sender.sendMessage(PluginConfig.color("&8&m--------------------------------"));
    }

    private static String formatNumber(double value) {
        if (value >= 1_000_000) return String.format("%.2fM", value / 1_000_000);
        if (value >= 10_000) return String.format("%.1fK", value / 1000);
        if (value >= 100) return String.format("%.0f", value);
        return String.format("%.1f", value);
    }

    @Nullable
    private LivingEntity getTargetMob(@NotNull Player player) {
        Entity target = player.getTargetEntity(8);
        if (target instanceof LivingEntity living) {
            return living;
        }
        return null;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command,
                                                @NotNull String alias, @NotNull String[] args) {
        if (args.length == 1) {
            return filter(Arrays.asList("reload", "check", "info", "setlevel", "setrank", "logros", "stats", "top"), args[0]);
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("top")) {
            return filter(List.of("damage", "kills"), args[1]);
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("setrank")) {
            return filter(Arrays.stream(MobRank.values()).map(Enum::name).collect(Collectors.toList()), args[1]);
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("setlevel")) {
            return filter(List.of("1", "10", "25", "50", "100"), args[1]);
        }
        return List.of();
    }

    private List<String> filter(List<String> options, String input) {
        String lower = input.toLowerCase(Locale.ROOT);
        List<String> result = new ArrayList<>();
        for (String o : options) {
            if (o.toLowerCase(Locale.ROOT).startsWith(lower)) {
                result.add(o);
            }
        }
        return result;
    }
}
