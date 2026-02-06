package com.example.lobby;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the GameSelectorGUI inventory-based game mode selection.
 */
public class GameSelectorGUITest {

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
    @DisplayName("GUI should open for player")
    void testGUIOpens() {
        PlayerMock player = server.addPlayer();
        // Clear messages from join
        while (player.nextMessage() != null) {}

        plugin.getGameSelectorGUI().openGUI(player);

        InventoryView view = player.getOpenInventory();
        assertNotNull(view, "Player should have an open inventory");
    }

    @Test
    @DisplayName("GUI should have 27 slots (3 rows)")
    void testGUISize() {
        PlayerMock player = server.addPlayer();
        plugin.getGameSelectorGUI().openGUI(player);

        InventoryView view = player.getOpenInventory();
        Inventory topInventory = view.getTopInventory();
        assertEquals(27, topInventory.getSize(), "GUI should have 27 slots");
    }

    @Test
    @DisplayName("GUI should have Survival option at slot 11")
    void testSurvivalItemAtSlot11() {
        PlayerMock player = server.addPlayer();
        plugin.getGameSelectorGUI().openGUI(player);

        Inventory topInventory = player.getOpenInventory().getTopInventory();
        ItemStack survivalItem = topInventory.getItem(11);

        assertNotNull(survivalItem, "Survival item should exist at slot 11");
        assertEquals(Material.GRASS_BLOCK, survivalItem.getType(), "Survival item should be a grass block");
    }

    @Test
    @DisplayName("GUI should have Skyblock option at slot 15")
    void testSkyblockItemAtSlot15() {
        PlayerMock player = server.addPlayer();
        plugin.getGameSelectorGUI().openGUI(player);

        Inventory topInventory = player.getOpenInventory().getTopInventory();
        ItemStack skyblockItem = topInventory.getItem(15);

        assertNotNull(skyblockItem, "Skyblock item should exist at slot 15");
        assertEquals(Material.OAK_SAPLING, skyblockItem.getType(), "Skyblock item should be an oak sapling");
    }

    @Test
    @DisplayName("GUI border slots should be filled with glass panes")
    void testBorderFilledWithGlassPanes() {
        PlayerMock player = server.addPlayer();
        plugin.getGameSelectorGUI().openGUI(player);

        Inventory topInventory = player.getOpenInventory().getTopInventory();

        // Check a few border slots (not 11 or 15)
        for (int slot : new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 12, 13, 14, 16, 17, 18, 19, 20, 21, 22, 23, 24, 25, 26}) {
            ItemStack item = topInventory.getItem(slot);
            assertNotNull(item, "Slot " + slot + " should have an item");
            assertEquals(Material.GRAY_STAINED_GLASS_PANE, item.getType(),
                    "Slot " + slot + " should be a gray glass pane");
        }
    }

    @Test
    @DisplayName("Survival item should have display name")
    void testSurvivalItemHasName() {
        PlayerMock player = server.addPlayer();
        plugin.getGameSelectorGUI().openGUI(player);

        Inventory topInventory = player.getOpenInventory().getTopInventory();
        ItemStack survivalItem = topInventory.getItem(11);

        assertNotNull(survivalItem);
        assertNotNull(survivalItem.getItemMeta());
        assertNotNull(survivalItem.getItemMeta().getDisplayName());
        assertTrue(survivalItem.getItemMeta().getDisplayName().contains("Survival"),
                "Survival item should contain 'Survival' in its name");
    }

    @Test
    @DisplayName("Skyblock item should have display name")
    void testSkyblockItemHasName() {
        PlayerMock player = server.addPlayer();
        plugin.getGameSelectorGUI().openGUI(player);

        Inventory topInventory = player.getOpenInventory().getTopInventory();
        ItemStack skyblockItem = topInventory.getItem(15);

        assertNotNull(skyblockItem);
        assertNotNull(skyblockItem.getItemMeta());
        assertNotNull(skyblockItem.getItemMeta().getDisplayName());
        assertTrue(skyblockItem.getItemMeta().getDisplayName().contains("Skyblock"),
                "Skyblock item should contain 'Skyblock' in its name");
    }
}
