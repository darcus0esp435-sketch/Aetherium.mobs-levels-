package com.aetherium.moblevels.util;

import org.bukkit.NamespacedKey;
import org.bukkit.plugin.Plugin;

/**
 * Centralized NamespacedKeys for PersistentDataContainer.
 */
public final class Keys {

    public static NamespacedKey LEVEL;
    public static NamespacedKey RANK;
    public static NamespacedKey ASSIGNED; // flag that level was already assigned
    public static NamespacedKey ORIGINAL_MAX_HEALTH;
    public static NamespacedKey ORIGINAL_DAMAGE;
    public static NamespacedKey ORIGINAL_ARMOR;
    public static NamespacedKey ORIGINAL_TOUGHNESS;
    public static NamespacedKey ORIGINAL_SPEED;

    private Keys() {}

    public static void init(Plugin plugin) {
        LEVEL = new NamespacedKey(plugin, "level");
        RANK = new NamespacedKey(plugin, "rank");
        ASSIGNED = new NamespacedKey(plugin, "assigned");
        ORIGINAL_MAX_HEALTH = new NamespacedKey(plugin, "orig_max_health");
        ORIGINAL_DAMAGE = new NamespacedKey(plugin, "orig_damage");
        ORIGINAL_ARMOR = new NamespacedKey(plugin, "orig_armor");
        ORIGINAL_TOUGHNESS = new NamespacedKey(plugin, "orig_toughness");
        ORIGINAL_SPEED = new NamespacedKey(plugin, "orig_speed");
    }
}
