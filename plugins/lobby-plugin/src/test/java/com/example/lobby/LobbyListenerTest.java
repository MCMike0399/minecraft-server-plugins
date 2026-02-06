package com.example.lobby;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.block.Block;
import org.bukkit.entity.Item;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for LobbyListener - join events, world protection, and item interaction.
 */
public class LobbyListenerTest {

    private ServerMock server;
    private LobbyPlugin plugin;

    @BeforeEach
    public void setUp() {
        server = MockBukkit.mock();
        server.addSimpleWorld("lobby");
        plugin = MockBukkit.load(LobbyPlugin.class);
    }

    @AfterEach
    public void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    @DisplayName("Player inventory should be cleared on join")
    void testInventoryClearedOnJoin() {
        PlayerMock player = server.addPlayer();
        // Only the selector item should be present (slot 4)
        int nonNullCount = 0;
        for (int i = 0; i < player.getInventory().getSize(); i++) {
            if (player.getInventory().getItem(i) != null) {
                nonNullCount++;
            }
        }
        assertEquals(1, nonNullCount, "Only the selector item should be in inventory");
    }

    @Test
    @DisplayName("Selector item should be in the correct slot (4)")
    void testSelectorItemSlot() {
        PlayerMock player = server.addPlayer();
        ItemStack item = player.getInventory().getItem(4);
        assertNotNull(item, "Selector item should be in slot 4");
        assertEquals(Material.COMPASS, item.getType());
    }

    @Test
    @DisplayName("Selector item should have custom display name")
    void testSelectorItemHasDisplayName() {
        PlayerMock player = server.addPlayer();
        ItemStack item = player.getInventory().getItem(4);
        assertNotNull(item);
        assertNotNull(item.getItemMeta());
        assertTrue(item.getItemMeta().getDisplayName().contains("Game Selector"),
                "Selector item should have 'Game Selector' in its name");
    }

    @Test
    @DisplayName("Damage should be cancelled in lobby world")
    void testDamageCancelledInLobby() {
        PlayerMock player = server.addPlayer();
        // Player is in the default world (fallback for lobby)
        EntityDamageEvent damageEvent = new EntityDamageEvent(
                player, EntityDamageEvent.DamageCause.FALL, 5.0);
        server.getPluginManager().callEvent(damageEvent);
        assertTrue(damageEvent.isCancelled(), "Damage should be cancelled in lobby");
    }

    @Test
    @DisplayName("Food level change should be cancelled in lobby world")
    void testFoodLevelCancelledInLobby() {
        PlayerMock player = server.addPlayer();
        FoodLevelChangeEvent foodEvent = new FoodLevelChangeEvent(player, 10);
        server.getPluginManager().callEvent(foodEvent);
        assertTrue(foodEvent.isCancelled(), "Food level change should be cancelled in lobby");
    }
}
