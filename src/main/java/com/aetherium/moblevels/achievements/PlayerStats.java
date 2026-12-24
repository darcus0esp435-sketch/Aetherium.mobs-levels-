package com.aetherium.moblevels.achievements;

import com.aetherium.moblevels.data.MobRank;
import org.jetbrains.annotations.NotNull;

import java.util.EnumMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Per-player combat stats used for achievements.
 */
public final class PlayerStats {

    private final UUID uuid;
    private double totalDamage;
    private double highestHit;
    private int totalKills;
    private final Map<MobRank, Double> damageByRank = new EnumMap<>(MobRank.class);
    private final Map<MobRank, Integer> killsByRank = new EnumMap<>(MobRank.class);
    private final Set<String> unlocked = new HashSet<>();
    private boolean dirty;

    public PlayerStats(UUID uuid) {
        this.uuid = uuid;
        for (MobRank rank : MobRank.values()) {
            damageByRank.put(rank, 0.0);
            killsByRank.put(rank, 0);
        }
    }

    public UUID getUuid() {
        return uuid;
    }

    public double getTotalDamage() {
        return totalDamage;
    }

    public void addDamage(double amount, @NotNull MobRank rank) {
        if (amount <= 0) return;
        totalDamage += amount;
        damageByRank.merge(rank, amount, Double::sum);
        if (amount > highestHit) {
            highestHit = amount;
        }
        dirty = true;
    }

    public void addKill(@NotNull MobRank rank) {
        totalKills++;
        killsByRank.merge(rank, 1, Integer::sum);
        dirty = true;
    }

    public double getHighestHit() {
        return highestHit;
    }

    public int getTotalKills() {
        return totalKills;
    }

    public double getDamageByRank(@NotNull MobRank rank) {
        return damageByRank.getOrDefault(rank, 0.0);
    }

    public int getKillsByRank(@NotNull MobRank rank) {
        return killsByRank.getOrDefault(rank, 0);
    }

    public boolean isUnlocked(@NotNull String achievementId) {
        return unlocked.contains(achievementId);
    }

    public void unlock(@NotNull String achievementId) {
        if (unlocked.add(achievementId)) {
            dirty = true;
        }
    }

    @NotNull
    public Set<String> getUnlocked() {
        return Set.copyOf(unlocked);
    }

    public boolean isDirty() {
        return dirty;
    }

    public void clearDirty() {
        dirty = false;
    }

    // --- Serialization helpers ---

    public void setTotalDamage(double v) { this.totalDamage = v; }
    public void setHighestHit(double v) { this.highestHit = v; }
    public void setTotalKills(int v) { this.totalKills = v; }
    public void setDamageByRank(@NotNull MobRank rank, double v) { damageByRank.put(rank, v); }
    public void setKillsByRank(@NotNull MobRank rank, int v) { killsByRank.put(rank, v); }
    public void loadUnlocked(@NotNull Set<String> ids) { unlocked.clear(); unlocked.addAll(ids); }
}
