package com.koreanlearning.api.features.learningprogress.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

class XpPolicyTest {
    @Test
    void appliesAccuracyBonusAndStreakMultiplierAtBoundaries() {
        assertEquals(10, XpPolicy.calculate(10, 80, 6, 1));
        assertEquals(17, XpPolicy.calculate(10, 90, 7, 1));
        assertEquals(24, XpPolicy.calculate(10, 100, 14, 1));
        assertEquals(30, XpPolicy.calculate(10, 100, 30, 1));
    }

    @Test
    void appliesRepeatMultiplierWithoutGivingNegativeXp() {
        assertEquals(6, XpPolicy.calculate(20, null, 0, .3));
        assertEquals(0, XpPolicy.calculate(20, null, 0, 0));
    }

    @Test
    void rejectsInvalidInputs() {
        assertThrows(IllegalArgumentException.class, () -> XpPolicy.calculate(-1, null, 0, 1));
        assertThrows(IllegalArgumentException.class, () -> XpPolicy.calculate(1, 101, 0, 1));
        assertThrows(IllegalArgumentException.class, () -> XpPolicy.calculate(1, null, -1, 1));
        assertThrows(IllegalArgumentException.class, () -> XpPolicy.calculate(1, null, 0, 1.1));
    }

    @Test
    void mapsXpToConfiguredLevelBands() {
        assertEquals(1, XpPolicy.level(0));
        assertEquals(6, XpPolicy.level(501));
        assertEquals(16, XpPolicy.level(2501));
        assertEquals(100, XpPolicy.level(200_000));
        assertEquals("고급 TOPIK5–6", XpPolicy.title(100));
    }

    @Test
    void exposesStreakMultiplierBoundaries() {
        assertEquals(1.0, XpPolicy.streakMultiplier(6));
        assertEquals(1.1, XpPolicy.streakMultiplier(7));
        assertEquals(1.2, XpPolicy.streakMultiplier(14));
        assertEquals(1.5, XpPolicy.streakMultiplier(30));
    }
}
