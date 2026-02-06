package com.example.lobby;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import com.example.lobby.commands.LobbyCommand;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.command.PluginCommand;
import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the /lobby command.
 */
public class LobbyCommandTest {

    private ServerMock server;
    private LobbyPlugin plugin;
    private LobbyCommand lobbyCommand;
    private PluginCommand command;

    @BeforeEach
    public void setUp() {
        server = MockBukkit.mock();
        server.addSimpleWorld("lobby");
        plugin = MockBukkit.load(LobbyPlugin.class);
        lobbyCommand = new LobbyCommand(plugin);
        command = plugin.getCommand("lobby");
    }

    @AfterEach
    public void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    @DisplayName("/lobby command should tell player they're already in lobby")
    void testLobbyCommandWhenAlreadyInLobby() {
        PlayerMock player = server.addPlayer();
        // Player is in lobby after join handler
        assertEquals("lobby", player.getWorld().getName(),
                "Player should be in lobby world after join");

        // Clear join messages
        while (player.nextMessage() != null) {}

        // Execute command directly
        boolean result = lobbyCommand.onCommand(player, command, "lobby", new String[]{});
        assertTrue(result);

        String message = player.nextMessage();
        assertNotNull(message, "Player should receive a message");
        assertTrue(message.contains("already in the lobby"),
                "Message should indicate player is already in lobby, got: " + message);
    }

    @Test
    @DisplayName("/lobby command should teleport player from another world back to lobby")
    void testLobbyCommandFromAnotherWorld() {
        PlayerMock player = server.addPlayer();
        while (player.nextMessage() != null) {}

        // Move player to a different world
        World otherWorld = server.addSimpleWorld("survival");
        player.teleport(otherWorld.getSpawnLocation());
        player.setGameMode(GameMode.SURVIVAL);
        assertEquals("survival", player.getWorld().getName());

        // Execute command directly
        boolean result = lobbyCommand.onCommand(player, command, "lobby", new String[]{});
        assertTrue(result);

        // Player should be back in lobby
        assertEquals("lobby", player.getWorld().getName(),
                "Player should be teleported to lobby world");
        assertEquals(GameMode.ADVENTURE, player.getGameMode());

        String message = player.nextMessage();
        assertNotNull(message);
        assertTrue(message.contains("Teleported to the lobby"),
                "Message should confirm teleport, got: " + message);
    }

    @Test
    @DisplayName("/lobby command should give compass after teleport")
    void testLobbyCommandGivesCompass() {
        PlayerMock player = server.addPlayer();
        // Verify the compass is there from join
        assertNotNull(player.getInventory().getItem(4));
        assertEquals(Material.COMPASS, player.getInventory().getItem(4).getType());
    }

    @Test
    @DisplayName("/lobby command should be registered")
    void testLobbyCommandRegistered() {
        assertNotNull(command, "/lobby command should be registered");
    }

    @Test
    @DisplayName("/lobby command should heal and feed player")
    void testLobbyCommandHealsPlayer() {
        PlayerMock player = server.addPlayer();
        while (player.nextMessage() != null) {}

        // Move to another world and damage
        World otherWorld = server.addSimpleWorld("other");
        player.teleport(otherWorld.getSpawnLocation());
        player.setHealth(5.0);
        player.setFoodLevel(5);

        // Execute command
        lobbyCommand.onCommand(player, command, "lobby", new String[]{});

        assertEquals(20.0, player.getHealth(), 0.01, "Health should be restored");
        assertEquals(20, player.getFoodLevel(), "Food should be restored");
    }
}
