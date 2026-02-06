package com.example.skyblock;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the SkyblockPlugin main class and plugin lifecycle.
 */
public class SkyblockPluginTest {

    private ServerMock server;
    private SkyblockPlugin plugin;

    @BeforeEach
    public void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(SkyblockPlugin.class);
    }

    @AfterEach
    public void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    @DisplayName("Plugin should enable successfully")
    void testPluginEnables() {
        assertTrue(plugin.isEnabled());
    }

    @Test
    @DisplayName("Plugin instance should be accessible via static getter")
    void testPluginInstance() {
        assertNotNull(SkyblockPlugin.getInstance());
        assertSame(plugin, SkyblockPlugin.getInstance());
    }

    @Test
    @DisplayName("Config should load skyblock world name")
    void testConfigLoadsSkyblockWorldName() {
        assertEquals("skyblock", plugin.getSkyblockWorldName());
    }

    @Test
    @DisplayName("Island manager should be initialized")
    void testIslandManagerInitialized() {
        assertNotNull(plugin.getIslandManager());
    }

    @Test
    @DisplayName("Challenge manager should be initialized")
    void testChallengeManagerInitialized() {
        assertNotNull(plugin.getChallengeManager());
    }

    @Test
    @DisplayName("Skyblock world should be created")
    void testSkyblockWorldCreated() {
        assertNotNull(plugin.getSkyblockWorld(), "Skyblock world should exist");
        assertEquals("skyblock", plugin.getSkyblockWorld().getName());
    }

    @Test
    @DisplayName("Island count should start at zero")
    void testInitialIslandCount() {
        assertEquals(0, plugin.getIslandManager().getIslandCount());
    }

    @Test
    @DisplayName("/island command should be registered")
    void testIslandCommandRegistered() {
        assertNotNull(server.getCommandMap().getCommand("island"),
                "/island command should be registered");
    }

    @Test
    @DisplayName("/challenges command should be registered")
    void testChallengesCommandRegistered() {
        assertNotNull(server.getCommandMap().getCommand("challenges"),
                "/challenges command should be registered");
    }

    @Test
    @DisplayName("Plugin should disable cleanly")
    void testPluginDisables() {
        // Create an island first
        PlayerMock player = server.addPlayer();
        plugin.getIslandManager().createIsland(player);
        assertEquals(1, plugin.getIslandManager().getIslandCount());

        // Disable and re-enable to test save/load
        plugin.onDisable();
        // No exception should be thrown
    }
}
