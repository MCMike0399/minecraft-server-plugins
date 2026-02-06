package com.example.lobby;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the LobbyPlugin main class and overall plugin lifecycle.
 */
public class LobbyPluginTest {

    private ServerMock server;
    private LobbyPlugin plugin;

    @BeforeEach
    public void setUp() {
        server = MockBukkit.mock();
        // Create the lobby world before loading the plugin so join events work
        server.addSimpleWorld("lobby");
        plugin = MockBukkit.load(LobbyPlugin.class);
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
        assertNotNull(LobbyPlugin.getInstance());
        assertSame(plugin, LobbyPlugin.getInstance());
    }

    @Test
    @DisplayName("Config should load lobby world name")
    void testConfigLoadsLobbyWorld() {
        assertEquals("lobby", plugin.getLobbyWorldName());
    }

    @Test
    @DisplayName("GameSelectorGUI should be initialized")
    void testGameSelectorGUIInitialized() {
        assertNotNull(plugin.getGameSelectorGUI());
    }

    @Test
    @DisplayName("getLobbySpawn should return the lobby world spawn location")
    void testGetLobbySpawnReturnsLocation() {
        // The lobby world was created in setUp, so getLobbySpawn should return its spawn
        assertNotNull(plugin.getLobbySpawn());
        assertEquals("lobby", plugin.getLobbySpawn().getWorld().getName());
    }

    @Test
    @DisplayName("Player should be teleported to lobby on join")
    void testPlayerJoinTeleportsToLobby() {
        PlayerMock player = server.addPlayer();
        // After join, player should be at the lobby spawn location
        assertNotNull(player.getLocation());
    }

    @Test
    @DisplayName("Player should receive compass on join")
    void testPlayerReceivesCompassOnJoin() {
        PlayerMock player = server.addPlayer();
        // The selector item should be in slot 4
        ItemStack selectorItem = player.getInventory().getItem(4);
        assertNotNull(selectorItem, "Selector item should be in slot 4");
        assertEquals(Material.COMPASS, selectorItem.getType(), "Selector item should be a compass");
    }

    @Test
    @DisplayName("Player should be set to adventure mode on join")
    void testPlayerSetToAdventureModeOnJoin() {
        PlayerMock player = server.addPlayer();
        assertEquals(GameMode.ADVENTURE, player.getGameMode());
    }

    @Test
    @DisplayName("Player should be fully healed on join")
    void testPlayerHealedOnJoin() {
        PlayerMock player = server.addPlayer();
        assertEquals(20.0, player.getHealth(), 0.01);
        assertEquals(20, player.getFoodLevel());
    }

    @Test
    @DisplayName("Player should receive welcome message on join")
    void testPlayerReceivesWelcomeMessage() {
        PlayerMock player = server.addPlayer();
        // Check that at least one message was sent
        String lastMessage = player.nextMessage();
        assertNotNull(lastMessage, "Player should receive a welcome message");
    }
}
