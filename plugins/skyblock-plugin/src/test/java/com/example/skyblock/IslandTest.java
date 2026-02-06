package com.example.skyblock;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.WorldMock;
import org.bukkit.Location;
import org.junit.jupiter.api.*;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the Island data model.
 */
public class IslandTest {

    private ServerMock server;

    @BeforeEach
    public void setUp() {
        server = MockBukkit.mock();
    }

    @AfterEach
    public void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    @DisplayName("Island should store owner UUID correctly")
    void testIslandOwnerUUID() {
        UUID ownerUUID = UUID.randomUUID();
        Island island = new Island(ownerUUID, "TestPlayer", 0, 500);
        assertEquals(ownerUUID, island.getOwnerUUID());
    }

    @Test
    @DisplayName("Island should store owner name correctly")
    void testIslandOwnerName() {
        UUID ownerUUID = UUID.randomUUID();
        Island island = new Island(ownerUUID, "TestPlayer", 0, 500);
        assertEquals("TestPlayer", island.getOwnerName());
    }

    @Test
    @DisplayName("Island should store index correctly")
    void testIslandIndex() {
        UUID ownerUUID = UUID.randomUUID();
        Island island = new Island(ownerUUID, "TestPlayer", 5, 500);
        assertEquals(5, island.getIslandIndex());
    }

    @Test
    @DisplayName("First island should be at origin (0, 0)")
    void testFirstIslandPosition() {
        UUID ownerUUID = UUID.randomUUID();
        Island island = new Island(ownerUUID, "TestPlayer", 0, 500);
        assertEquals(0, island.getCenterX());
        assertEquals(0, island.getCenterZ());
    }

    @Test
    @DisplayName("Second island should be offset by spacing")
    void testSecondIslandPosition() {
        UUID ownerUUID = UUID.randomUUID();
        Island island = new Island(ownerUUID, "TestPlayer", 1, 500);
        assertEquals(500, island.getCenterX());
        assertEquals(0, island.getCenterZ());
    }

    @Test
    @DisplayName("Island grid should wrap rows correctly")
    void testIslandGridWrapping() {
        UUID ownerUUID = UUID.randomUUID();
        // Index 100 should be in the second row (grid width = 100)
        Island island = new Island(ownerUUID, "TestPlayer", 100, 500);
        assertEquals(0, island.getCenterX());
        assertEquals(500, island.getCenterZ());
    }

    @Test
    @DisplayName("Island grid should calculate arbitrary positions correctly")
    void testIslandGridArbitraryPosition() {
        UUID ownerUUID = UUID.randomUUID();
        // Index 103 -> x = (103 % 100) * 500 = 1500, z = (103 / 100) * 500 = 500
        Island island = new Island(ownerUUID, "TestPlayer", 103, 500);
        assertEquals(1500, island.getCenterX());
        assertEquals(500, island.getCenterZ());
    }

    @Test
    @DisplayName("Home location should be at center with correct Y level")
    void testHomeLocation() {
        UUID ownerUUID = UUID.randomUUID();
        Island island = new Island(ownerUUID, "TestPlayer", 0, 500);

        WorldMock world = new WorldMock();
        Location home = island.getHomeLocation(world);

        assertEquals(0.5, home.getX(), 0.01);
        assertEquals(101.0, home.getY(), 0.01);
        assertEquals(0.5, home.getZ(), 0.01);
        assertSame(world, home.getWorld());
    }

    @Test
    @DisplayName("Island should have creation timestamp")
    void testCreationTimestamp() {
        UUID ownerUUID = UUID.randomUUID();
        long before = System.currentTimeMillis();
        Island island = new Island(ownerUUID, "TestPlayer", 0, 500);
        long after = System.currentTimeMillis();

        assertTrue(island.getCreatedAt() >= before);
        assertTrue(island.getCreatedAt() <= after);
    }

    @Test
    @DisplayName("Island should be resettable by default")
    void testIslandResettableByDefault() {
        UUID ownerUUID = UUID.randomUUID();
        Island island = new Island(ownerUUID, "TestPlayer", 0, 500);
        assertTrue(island.isResettable());
    }

    @Test
    @DisplayName("Island resettable flag can be toggled")
    void testIslandResettableToggle() {
        UUID ownerUUID = UUID.randomUUID();
        Island island = new Island(ownerUUID, "TestPlayer", 0, 500);
        island.setResettable(false);
        assertFalse(island.isResettable());
        island.setResettable(true);
        assertTrue(island.isResettable());
    }

    @Test
    @DisplayName("Island created from saved data should preserve coordinates")
    void testIslandFromSavedData() {
        UUID ownerUUID = UUID.randomUUID();
        long timestamp = 1234567890L;
        Island island = new Island(ownerUUID, "TestPlayer", 5, 2500, 1000, timestamp);

        assertEquals(ownerUUID, island.getOwnerUUID());
        assertEquals("TestPlayer", island.getOwnerName());
        assertEquals(5, island.getIslandIndex());
        assertEquals(2500, island.getCenterX());
        assertEquals(1000, island.getCenterZ());
        assertEquals(timestamp, island.getCreatedAt());
    }

    @Test
    @DisplayName("Different spacings should produce different positions")
    void testDifferentSpacings() {
        UUID ownerUUID = UUID.randomUUID();
        Island island200 = new Island(ownerUUID, "TestPlayer", 3, 200);
        Island island1000 = new Island(ownerUUID, "TestPlayer", 3, 1000);

        assertEquals(600, island200.getCenterX());   // 3 * 200
        assertEquals(3000, island1000.getCenterX());  // 3 * 1000
    }
}
