package com.example.skyblock;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import com.example.skyblock.commands.IslandCommand;
import org.bukkit.command.PluginCommand;
import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the /island and /challenges commands.
 */
public class IslandCommandTest {

    private ServerMock server;
    private SkyblockPlugin plugin;
    private IslandCommand islandCommand;
    private PluginCommand command;
    private PluginCommand challengesCmd;

    @BeforeEach
    public void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(SkyblockPlugin.class);
        islandCommand = new IslandCommand(plugin);
        command = plugin.getCommand("island");
        challengesCmd = plugin.getCommand("challenges");
    }

    @AfterEach
    public void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    @DisplayName("/island with no args should show help")
    void testIslandHelp() {
        PlayerMock player = server.addPlayer();
        while (player.nextMessage() != null) {}

        boolean result = islandCommand.onCommand(player, command, "island", new String[]{});
        assertTrue(result);

        String message = player.nextMessage();
        assertNotNull(message, "Should receive help text");
        assertTrue(message.contains("Skyblock Commands"),
                "First message should be the help header, got: " + message);
    }

    @Test
    @DisplayName("/island create should create an island")
    void testIslandCreate() {
        PlayerMock player = server.addPlayer();
        while (player.nextMessage() != null) {}

        boolean result = islandCommand.onCommand(player, command, "island", new String[]{"create"});
        assertTrue(result);

        String msg = player.nextMessage();
        assertNotNull(msg);
        assertTrue(msg.contains("Creating your island"),
                "Should show creating message, got: " + msg);

        assertTrue(plugin.getIslandManager().hasIsland(player.getUniqueId()),
                "Player should have an island after /island create");
    }

    @Test
    @DisplayName("/island create should fail for player with existing island")
    void testIslandCreateDuplicate() {
        PlayerMock player = server.addPlayer();
        while (player.nextMessage() != null) {}

        // Create first island
        islandCommand.onCommand(player, command, "island", new String[]{"create"});
        while (player.nextMessage() != null) {}

        // Try to create again
        islandCommand.onCommand(player, command, "island", new String[]{"create"});
        String message = player.nextMessage();
        assertNotNull(message);
        assertTrue(message.contains("already have an island"),
                "Should inform player they already have an island, got: " + message);
    }

    @Test
    @DisplayName("/island home should teleport to island")
    void testIslandHome() {
        PlayerMock player = server.addPlayer();
        while (player.nextMessage() != null) {}

        // Create island first
        islandCommand.onCommand(player, command, "island", new String[]{"create"});
        while (player.nextMessage() != null) {}

        // Move player away
        player.teleport(player.getLocation().add(100, 0, 100));

        // Go home
        islandCommand.onCommand(player, command, "island", new String[]{"home"});

        String message = player.nextMessage();
        assertNotNull(message);
        assertTrue(message.contains("Teleported to your island"),
                "Should confirm teleport to island, got: " + message);
    }

    @Test
    @DisplayName("/island home should fail without island")
    void testIslandHomeWithoutIsland() {
        PlayerMock player = server.addPlayer();
        while (player.nextMessage() != null) {}

        islandCommand.onCommand(player, command, "island", new String[]{"home"});

        String message = player.nextMessage();
        assertNotNull(message);
        assertTrue(message.contains("don't have an island"),
                "Should tell player they don't have an island, got: " + message);
    }

    @Test
    @DisplayName("/island reset should reset the island")
    void testIslandReset() {
        PlayerMock player = server.addPlayer();
        while (player.nextMessage() != null) {}

        // Create first
        islandCommand.onCommand(player, command, "island", new String[]{"create"});
        while (player.nextMessage() != null) {}

        // Reset
        islandCommand.onCommand(player, command, "island", new String[]{"reset"});

        String msg = player.nextMessage();
        assertNotNull(msg);
        assertTrue(msg.contains("Resetting your island"),
                "Should show resetting message, got: " + msg);

        assertTrue(plugin.getIslandManager().hasIsland(player.getUniqueId()),
                "Island should still exist after reset");
    }

    @Test
    @DisplayName("/island reset should fail without island")
    void testIslandResetWithoutIsland() {
        PlayerMock player = server.addPlayer();
        while (player.nextMessage() != null) {}

        islandCommand.onCommand(player, command, "island", new String[]{"reset"});

        String message = player.nextMessage();
        assertNotNull(message);
        assertTrue(message.contains("don't have an island"),
                "Should tell player they don't have an island, got: " + message);
    }

    @Test
    @DisplayName("/island challenge without ID should show usage")
    void testIslandChallengeNoId() {
        PlayerMock player = server.addPlayer();
        while (player.nextMessage() != null) {}

        islandCommand.onCommand(player, command, "island", new String[]{"challenge"});

        String message = player.nextMessage();
        assertNotNull(message);
        assertTrue(message.contains("Usage") || message.contains("challenge"),
                "Should show usage information, got: " + message);
    }

    @Test
    @DisplayName("/challenges should show challenge list")
    void testChallengesCommand() {
        PlayerMock player = server.addPlayer();
        while (player.nextMessage() != null) {}

        islandCommand.onCommand(player, challengesCmd, "challenges", new String[]{});

        String message = player.nextMessage();
        assertNotNull(message, "Should receive challenges output");
        assertTrue(message.contains("Challenges"),
                "Should show challenges header, got: " + message);
    }
}
