package com.example.lobby.commands;

import com.example.lobby.LobbyPlugin;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.Material;

import java.util.Arrays;

/**
 * /lobby command - Teleports the player back to the lobby world.
 */
public class LobbyCommand implements CommandExecutor {

    private final LobbyPlugin plugin;

    public LobbyCommand(LobbyPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(ChatColor.RED + "This command can only be used by players!");
            return true;
        }

        // Check if already in lobby
        if (player.getWorld().getName().equals(plugin.getLobbyWorldName())) {
            player.sendMessage(ChatColor.YELLOW + "You are already in the lobby!");
            return true;
        }

        // Teleport to lobby
        player.teleport(plugin.getLobbySpawn());

        // Clear inventory and give selector
        player.getInventory().clear();
        player.getInventory().setItem(4, createSelectorItem());

        // Set adventure mode
        player.setGameMode(GameMode.ADVENTURE);

        // Heal and feed
        player.setHealth(20.0);
        player.setFoodLevel(20);
        player.setSaturation(20.0f);

        player.sendMessage(ChatColor.GREEN + "Teleported to the lobby!");
        return true;
    }

    /**
     * Create the selector item for the lobby.
     */
    private ItemStack createSelectorItem() {
        String itemName = plugin.getConfig().getString("selector-item", "COMPASS");
        Material material = Material.valueOf(itemName.toUpperCase());

        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(ChatColor.GREEN + "" + ChatColor.BOLD + "Game Selector " + ChatColor.GRAY + "(Right-Click)");
            meta.setLore(Arrays.asList(
                    ChatColor.GRAY + "Right-click to choose",
                    ChatColor.GRAY + "a game mode to play!"
            ));
            item.setItemMeta(meta);
        }
        return item;
    }
}
