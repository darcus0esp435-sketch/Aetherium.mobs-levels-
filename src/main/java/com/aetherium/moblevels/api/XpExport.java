package com.aetherium.moblevels.api;

import com.aetherium.moblevels.data.MobProfile;
import com.aetherium.moblevels.data.MobRank;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import java.util.Optional;
import java.util.UUID;

/** Read-only kill snapshot for AETHERIUM Solo Leveling. */
public final class XpExport {
    private XpExport() {}
    public static Optional<KillSnapshot> snapshot(LivingEntity mob, Player killer) {
        if (mob == null || killer == null) return Optional.empty();
        MobLevelAPI api = MobLevelAPI.get();
        if (api == null || !api.hasLevel(mob)) return Optional.empty();
        MobProfile profile = api.getProfile(mob);
        if (profile == null) return Optional.empty();
        return Optional.of(new KillSnapshot(killer.getUniqueId(), mob.getType().name(),
                profile.getLevel(), profile.getRank(), api.getXpMultiplier(mob), api.isBoss(mob)));
    }
    public record KillSnapshot(UUID killerId, String entityType, int mobLevel,
                               MobRank rank, double xpMultiplier, boolean boss) {
        /** Relative factor only; this is not a drop probability. */
        public double dropWeight() {
            double rankBonus = switch (rank) {
                case NORMAL -> 1.0; case ELITE -> 1.35; case CHAMPION -> 1.75;
                case BOSS -> 2.4; case WORLD_BOSS -> 3.5;
            };
            return (1.0 + mobLevel / 100.0) * rankBonus * (boss ? 1.25 : 1.0);
        }
    }
}