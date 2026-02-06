package com.example.skyblock.listeners;

import com.example.skyblock.SkyblockPlugin;
import org.bukkit.ChatColor;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerRespawnEvent;

/**
 * Handles skyblock-specific events.
 * - Void death detection and island respawn
 * - Player respawn at island home
 */
public class SkyblockListener implements Listener {

    private final SkyblockPlugin plugin;

    public SkyblockListener(SkyblockPlugin plugin) {
        this.plugin = plugin;
    }

    /**
     * Handle void damage in the skyblock world.
     * Teleport player back to their island instead of dying.
     */
    @EventHandler
    public void onEntityDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }

        // Only handle void damage in the skyblock world
        if (!player.getWorld().getName().equals(plugin.getSkyblockWorldName())) {
            return;
        }

        if (event.getCause() != EntityDamageEvent.DamageCause.VOID) {
            return;
        }

        // Cancel the void damage
        event.setCancelled(true);

        // Teleport to island home if they have one
        var island = plugin.getIslandManager().getIsland(player.getUniqueId());
        if (island != null) {
            player.teleport(island.getHomeLocation(plugin.getSkyblockWorld()));
            player.setFallDistance(0);
            player.setHealth(player.getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue());
            player.sendMessage(ChatColor.YELLOW + "You fell into the void! Teleported back to your island.");
        } else {
            // No island - send them back to spawn/lobby
            player.teleport(plugin.getSkyblockWorld().getSpawnLocation());
            player.setFallDistance(0);
            player.sendMessage(ChatColor.RED + "You fell into the void! Use /island create to make an island.");
        }
    }

    /**
     * Handle player respawn in the skyblock world.
     * Respawn them at their island home.
     */
    @EventHandler
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();

        // Only handle respawns from the skyblock world
        if (!player.getWorld().getName().equals(plugin.getSkyblockWorldName())) {
            return;
        }

        var island = plugin.getIslandManager().getIsland(player.getUniqueId());
        if (island != null) {
            event.setRespawnLocation(island.getHomeLocation(plugin.getSkyblockWorld()));
        }
    }

    /**
     * Load challenge progress when a player joins.
     */
    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        plugin.getChallengeManager().loadPlayerProgress(player.getUniqueId());
    }
}
