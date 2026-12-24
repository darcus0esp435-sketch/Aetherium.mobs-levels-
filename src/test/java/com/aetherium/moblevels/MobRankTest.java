package com.aetherium.moblevels;

import com.aetherium.moblevels.data.MobRank;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MobRankTest {

    @Test
    void fromStringAcceptsValidNames() {
        assertEquals(MobRank.NORMAL, MobRank.fromString("NORMAL"));
        assertEquals(MobRank.ELITE, MobRank.fromString("elite"));
        assertEquals(MobRank.WORLD_BOSS, MobRank.fromString("world_boss"));
        assertEquals(MobRank.WORLD_BOSS, MobRank.fromString("WORLD BOSS"));
    }

    @Test
    void fromStringReturnsNullForInvalid() {
        assertNull(MobRank.fromString(null));
        assertNull(MobRank.fromString(""));
        assertNull(MobRank.fromString("LEGENDARY"));
    }

    @Test
    void allRanksExist() {
        assertEquals(5, MobRank.values().length);
    }
}
