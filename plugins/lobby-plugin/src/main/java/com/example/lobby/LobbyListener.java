package com.example.lobby;

import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

/**
 * Handles lobby-related events:
 * - Teleport players to lobby on join
 * - Open GUI on selector item interaction
 * - Protect lobby world from modifications
 */
public class LobbyListener implements Listener {

    private final LobbyPlugin plugin;
    private final Material selectorItem;

    public LobbyListener(LobbyPlugin plugin) {
        this.plugin = plugin;
        String itemName = plugin.getConfig().getString("selector-item", "COMPASS");
        this.selectorItem = Material.valueOf(itemName.toUpperCase());
    }

    /**
     * Teleport players to lobby on join and give them the selector item.
     */
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        // Teleport to lobby spawn
        player.teleport(plugin.getLobbySpawn());

        // Clear inventory and give selector item
        player.getInventory().clear();
        player.getInventory().setItem(4, createSelectorItem());

        // Set creative mode in lobby for flying and exploration
        player.setGameMode(GameMode.CREATIVE);

        // Heal and feed
        player.setHealth(20.0);
        player.setFoodLevel(20);
        player.setSaturation(20.0f);

        // Welcome message
        String welcomeMsg = plugin.getConfig().getString("messages.welcome",
                "&aWelcome to the server! &eRight-click the compass to select a game mode.");
        player.sendMessage(ChatColor.translateAlternateColorCodes('&', welcomeMsg));
    }

    /**
     * Open game selector GUI when player right-clicks the selector item.
     */
    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        // Only respond to right-click actions
        Action action = event.getAction();
        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        Player player = event.getPlayer();
        ItemStack item = event.getItem();

        if (item == null || item.getType() != selectorItem) {
            return;
        }

        // Check if player is in the lobby world
        if (!player.getWorld().getName().equals(plugin.getLobbyWorldName())) {
            return;
        }

        event.setCancelled(true);
        plugin.getGameSelectorGUI().openGUI(player);
    }

    /**
     * Prevent block breaking in the lobby world.
     */
    @EventHandler(priority = EventPriority.LOWEST)
    public void onBlockBreak(BlockBreakEvent event) {
        if (isInLobby(event.getPlayer())) {
            if (!event.getPlayer().hasPermission("lobby.admin")) {
                event.setCancelled(true);
            }
        }
    }

    /**
     * Prevent block placing in the lobby world.
     */
    @EventHandler(priority = EventPriority.LOWEST)
    public void onBlockPlace(BlockPlaceEvent event) {
        if (isInLobby(event.getPlayer())) {
            if (!event.getPlayer().hasPermission("lobby.admin")) {
                event.setCancelled(true);
            }
        }
    }

    /**
     * Prevent damage in the lobby world.
     */
    @EventHandler
    public void onEntityDamage(EntityDamageEvent event) {
        if (event.getEntity() instanceof Player player) {
            if (isInLobby(player)) {
                event.setCancelled(true);
            }
        }
    }

    /**
     * Prevent hunger in the lobby world.
     */
    @EventHandler
    public void onFoodLevelChange(FoodLevelChangeEvent event) {
        if (event.getEntity() instanceof Player player) {
            if (isInLobby(player)) {
                event.setCancelled(true);
            }
        }
    }

    /**
     * Prevent item dropping in the lobby world.
     */
    @EventHandler
    public void onItemDrop(PlayerDropItemEvent event) {
        if (isInLobby(event.getPlayer())) {
            event.setCancelled(true);
        }
    }

    /**
     * Check if a player is in the lobby world.
     */
    private boolean isInLobby(Player player) {
        return player.getWorld().getName().equals(plugin.getLobbyWorldName());
    }

    /**
     * Create the selector item (compass) with custom name and lore.
     */
    private ItemStack createSelectorItem() {
        ItemStack item = new ItemStack(selectorItem);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(ChatColor.GREEN + "" + ChatColor.BOLD + "Game Selector " + ChatColor.GRAY + "(Right-Click)");
            meta.setLore(java.util.Arrays.asList(
                    ChatColor.GRAY + "Right-click to choose",
                    ChatColor.GRAY + "a game mode to play!"
            ));
            item.setItemMeta(meta);
        }
        return item;
    }
}
