package com.example.lobby;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Arrays;
import java.util.List;

/**
 * Handles the game mode selection GUI.
 * Players open this inventory to pick between Survival, Skyblock, etc.
 */
public class GameSelectorGUI implements Listener {

    private static final String GUI_TITLE = ChatColor.DARK_PURPLE + "" + ChatColor.BOLD + "Select Game Mode";
    private static final int GUI_SIZE = 27; // 3 rows

    private final LobbyPlugin plugin;

    public GameSelectorGUI(LobbyPlugin plugin) {
        this.plugin = plugin;
    }

    /**
     * Open the game selector GUI for a player.
     */
    public void openGUI(Player player) {
        Inventory gui = Bukkit.createInventory(null, GUI_SIZE, GUI_TITLE);

        // Fill border with glass panes
        ItemStack border = createItem(Material.GRAY_STAINED_GLASS_PANE, " ", null);
        for (int i = 0; i < GUI_SIZE; i++) {
            gui.setItem(i, border);
        }

        // Survival mode - slot 11
        gui.setItem(11, createItem(
                Material.GRASS_BLOCK,
                ChatColor.GREEN + "" + ChatColor.BOLD + "Survival",
                Arrays.asList(
                        ChatColor.GRAY + "Classic survival gameplay",
                        ChatColor.GRAY + "Explore, build, and survive!",
                        "",
                        ChatColor.YELLOW + "Click to play!"
                )
        ));

        // Pizza Spleef mode - slot 13 (center)
        gui.setItem(13, createItem(
                Material.PUMPKIN_PIE,
                ChatColor.GOLD + "" + ChatColor.BOLD + "Pizza Spleef",
                Arrays.asList(
                        ChatColor.GRAY + "Battle on a giant pizza!",
                        ChatColor.GRAY + "Break blocks under opponents",
                        ChatColor.GRAY + "Collect toppings for power-ups!",
                        "",
                        ChatColor.YELLOW + "Click to play!"
                )
        ));

        // Skyblock mode - slot 15
        gui.setItem(15, createItem(
                Material.OAK_SAPLING,
                ChatColor.AQUA + "" + ChatColor.BOLD + "Skyblock",
                Arrays.asList(
                        ChatColor.GRAY + "Start on a tiny island",
                        ChatColor.GRAY + "Expand and complete challenges!",
                        "",
                        ChatColor.YELLOW + "Click to play!"
                )
        ));

        player.openInventory(gui);
    }

    /**
     * Handle clicks inside the game selector GUI.
     */
    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        if (event.getView().getTitle() == null || !event.getView().getTitle().equals(GUI_TITLE)) {
            return;
        }

        // Always cancel clicks in the GUI
        event.setCancelled(true);

        ItemStack clicked = event.getCurrentItem();
        if (clicked == null || clicked.getType() == Material.AIR || clicked.getType() == Material.GRAY_STAINED_GLASS_PANE) {
            return;
        }

        int slot = event.getRawSlot();

        if (slot == 11) {
            // Survival selected
            teleportToWorld(player, "survival");
        } else if (slot == 13) {
            // Pizza Spleef selected
            teleportToWorld(player, "pizzaspleef");
        } else if (slot == 15) {
            // Skyblock selected
            teleportToWorld(player, "skyblock");
        }

        player.closeInventory();
    }

    /**
     * Teleport a player to a configured world.
     */
    private void teleportToWorld(Player player, String gameMode) {
        ConfigurationSection worldsSection = plugin.getConfig().getConfigurationSection("worlds." + gameMode);
        if (worldsSection == null) {
            player.sendMessage(ChatColor.RED + "This game mode is not configured!");
            return;
        }

        String worldName = worldsSection.getString("world", "world");
        World world = Bukkit.getWorld(worldName);

        if (world == null) {
            player.sendMessage(ChatColor.RED + "World '" + worldName + "' is not loaded!");
            plugin.getLogger().warning("World '" + worldName + "' not found for game mode: " + gameMode);
            return;
        }

        // Check if spawn coordinates are configured
        List<Integer> spawnCoords = worldsSection.getIntegerList("spawn");
        Location targetLocation;

        if (spawnCoords != null && spawnCoords.size() >= 3) {
            targetLocation = new Location(world, spawnCoords.get(0), spawnCoords.get(1), spawnCoords.get(2));
        } else {
            targetLocation = world.getSpawnLocation();
        }

        player.teleport(targetLocation);

        String displayName = gameMode.substring(0, 1).toUpperCase() + gameMode.substring(1);
        player.sendMessage(ChatColor.GREEN + "Teleported to " + ChatColor.BOLD + displayName + ChatColor.GREEN + "!");
    }

    /**
     * Helper to create a named ItemStack with lore.
     */
    private ItemStack createItem(Material material, String name, List<String> lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(name);
            if (lore != null) {
                meta.setLore(lore);
            }
            item.setItemMeta(meta);
        }
        return item;
    }
}
