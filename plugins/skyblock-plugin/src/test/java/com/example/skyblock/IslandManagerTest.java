package com.example.skyblock;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.*;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for IslandManager - island creation, retrieval, and lifecycle.
 */
public class IslandManagerTest {

    private ServerMock server;
    private SkyblockPlugin plugin;
    private IslandManager islandManager;

    @BeforeEach
    public void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(SkyblockPlugin.class);
        islandManager = plugin.getIslandManager();
    }

    @AfterEach
    public void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    @DisplayName("Should create island for a new player")
    void testCreateIsland() {
        PlayerMock player = server.addPlayer();
        boolean result = islandManager.createIsland(player);
        assertTrue(result, "Island creation should succeed");
        assertEquals(1, islandManager.getIslandCount());
    }

    @Test
    @DisplayName("Should not create duplicate island for same player")
    void testNoDuplicateIsland() {
        PlayerMock player = server.addPlayer();
        assertTrue(islandManager.createIsland(player));
        assertFalse(islandManager.createIsland(player), "Duplicate island creation should fail");
        assertEquals(1, islandManager.getIslandCount());
    }

    @Test
    @DisplayName("Should report hasIsland correctly")
    void testHasIsland() {
        PlayerMock player = server.addPlayer();
        assertFalse(islandManager.hasIsland(player.getUniqueId()));
        islandManager.createIsland(player);
        assertTrue(islandManager.hasIsland(player.getUniqueId()));
    }

    @Test
    @DisplayName("Should retrieve island by player UUID")
    void testGetIsland() {
        PlayerMock player = server.addPlayer();
        islandManager.createIsland(player);

        Island island = islandManager.getIsland(player.getUniqueId());
        assertNotNull(island, "Should be able to retrieve created island");
        assertEquals(player.getUniqueId(), island.getOwnerUUID());
        assertEquals(player.getName(), island.getOwnerName());
    }

    @Test
    @DisplayName("Should return null for nonexistent island")
    void testGetNonexistentIsland() {
        UUID randomUUID = UUID.randomUUID();
        assertNull(islandManager.getIsland(randomUUID));
    }

    @Test
    @DisplayName("Multiple players should get different islands")
    void testMultipleIslands() {
        PlayerMock player1 = server.addPlayer();
        PlayerMock player2 = server.addPlayer();
        PlayerMock player3 = server.addPlayer();

        islandManager.createIsland(player1);
        islandManager.createIsland(player2);
        islandManager.createIsland(player3);

        assertEquals(3, islandManager.getIslandCount());

        Island island1 = islandManager.getIsland(player1.getUniqueId());
        Island island2 = islandManager.getIsland(player2.getUniqueId());
        Island island3 = islandManager.getIsland(player3.getUniqueId());

        // Islands should be at different positions
        assertNotEquals(island1.getCenterX(), island2.getCenterX(),
                "Islands should be at different X positions");
        assertNotEquals(island2.getCenterX(), island3.getCenterX(),
                "Islands should be at different X positions");
    }

    @Test
    @DisplayName("Islands should be spaced correctly (500 blocks)")
    void testIslandSpacing() {
        PlayerMock player1 = server.addPlayer();
        PlayerMock player2 = server.addPlayer();

        islandManager.createIsland(player1);
        islandManager.createIsland(player2);

        Island island1 = islandManager.getIsland(player1.getUniqueId());
        Island island2 = islandManager.getIsland(player2.getUniqueId());

        int distance = Math.abs(island2.getCenterX() - island1.getCenterX())
                + Math.abs(island2.getCenterZ() - island1.getCenterZ());
        assertEquals(500, distance, "Islands should be 500 blocks apart");
    }

    @Test
    @DisplayName("Player should be teleported to island after creation")
    void testPlayerTeleportedAfterCreation() {
        PlayerMock player = server.addPlayer();
        islandManager.createIsland(player);

        Island island = islandManager.getIsland(player.getUniqueId());
        assertNotNull(island);

        // Player should be at or near the island home location
        assertEquals(island.getHomeLocation(plugin.getSkyblockWorld()).getWorld(),
                player.getLocation().getWorld(),
                "Player should be in the skyblock world");
    }

    @Test
    @DisplayName("Island reset should succeed for existing island")
    void testResetIsland() {
        PlayerMock player = server.addPlayer();
        islandManager.createIsland(player);

        Island islandBefore = islandManager.getIsland(player.getUniqueId());
        long createdAtBefore = islandBefore.getCreatedAt();

        // Small delay to ensure different timestamp
        try { Thread.sleep(10); } catch (InterruptedException ignored) {}

        boolean result = islandManager.resetIsland(player);
        assertTrue(result, "Island reset should succeed");

        Island islandAfter = islandManager.getIsland(player.getUniqueId());
        assertNotNull(islandAfter);
        // Position should stay the same
        assertEquals(islandBefore.getCenterX(), islandAfter.getCenterX());
        assertEquals(islandBefore.getCenterZ(), islandAfter.getCenterZ());
        // But creation time should be updated
        assertTrue(islandAfter.getCreatedAt() > createdAtBefore,
                "Creation timestamp should be updated after reset");
    }

    @Test
    @DisplayName("Island reset should fail for player without island")
    void testResetNonexistentIsland() {
        PlayerMock player = server.addPlayer();
        assertFalse(islandManager.resetIsland(player),
                "Reset should fail for player without island");
    }

    @Test
    @DisplayName("Island count should remain consistent after reset")
    void testIslandCountAfterReset() {
        PlayerMock player = server.addPlayer();
        islandManager.createIsland(player);
        assertEquals(1, islandManager.getIslandCount());

        islandManager.resetIsland(player);
        assertEquals(1, islandManager.getIslandCount(),
                "Island count should remain the same after reset");
    }
}
