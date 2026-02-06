package com.example.pizzaspleef;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Pizza Spleef plugin.
 */
class PizzaSpleefPluginTest {

    @Test
    void testPlayerDataInitialization() {
        PlayerData data = new PlayerData(
                java.util.UUID.randomUUID(),
                "TestPlayer",
                3
        );

        assertEquals(3, data.getLives());
        assertEquals("TestPlayer", data.getPlayerName());
        assertFalse(data.isEliminated());
        assertEquals(0, data.getBlocksDestroyed());
        assertEquals(0, data.getToppingsCollected());
        assertFalse(data.hasGoldenEgg());
    }

    @Test
    void testPlayerDataLoseLife() {
        PlayerData data = new PlayerData(
                java.util.UUID.randomUUID(),
                "TestPlayer",
                3
        );

        data.loseLife();
        assertEquals(2, data.getLives());
        assertFalse(data.isEliminated());

        data.loseLife();
        assertEquals(1, data.getLives());
        assertFalse(data.isEliminated());

        data.loseLife();
        assertEquals(0, data.getLives());
        assertTrue(data.isEliminated());
    }

    @Test
    void testPlayerDataStats() {
        PlayerData data = new PlayerData(
                java.util.UUID.randomUUID(),
                "TestPlayer",
                3
        );

        data.incrementBlocksDestroyed();
        data.incrementBlocksDestroyed();
        assertEquals(2, data.getBlocksDestroyed());

        data.incrementToppingsCollected();
        assertEquals(1, data.getToppingsCollected());
    }

    @Test
    void testPlayerDataGoldenEgg() {
        PlayerData data = new PlayerData(
                java.util.UUID.randomUUID(),
                "TestPlayer",
                3
        );

        assertFalse(data.hasGoldenEgg());
        data.setHasGoldenEgg(true);
        assertTrue(data.hasGoldenEgg());
        assertTrue(data.getGoldenEggTime() > 0);
    }

    @Test
    void testToppingEffectFromMaterial() {
        assertEquals(ToppingEffect.OLIVE, ToppingEffect.fromMaterial("OBSIDIAN"));
        assertEquals(ToppingEffect.PEPPERONI, ToppingEffect.fromMaterial("REDSTONE_BLOCK"));
        assertEquals(ToppingEffect.PEPPER, ToppingEffect.fromMaterial("LIME_WOOL"));
        assertEquals(ToppingEffect.ONION, ToppingEffect.fromMaterial("WHITE_STAINED_GLASS"));
        assertEquals(ToppingEffect.SAUSAGE, ToppingEffect.fromMaterial("OAK_PLANKS"));
        assertEquals(ToppingEffect.MUSHROOM, ToppingEffect.fromMaterial("SOUL_SAND"));
        assertNull(ToppingEffect.fromMaterial("STONE"));
    }

    @Test
    void testToppingEffectProperties() {
        ToppingEffect olive = ToppingEffect.OLIVE;
        assertEquals("Olive", olive.getDisplayName());
        assertEquals("OBSIDIAN", olive.getMaterial());
        assertTrue(olive.affectsOthers());

        ToppingEffect pepperoni = ToppingEffect.PEPPERONI;
        assertEquals("Pepperoni", pepperoni.getDisplayName());
        assertFalse(pepperoni.affectsOthers());
    }
}
