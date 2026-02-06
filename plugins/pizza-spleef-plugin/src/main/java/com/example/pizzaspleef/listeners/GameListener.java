package com.example.pizzaspleef.listeners;

import com.example.pizzaspleef.ArenaManager;
import com.example.pizzaspleef.GameManager;
import com.example.pizzaspleef.PizzaSpleefPlugin;
import com.example.pizzaspleef.ToppingEffect;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;

/**
 * Handles game-related events for Pizza Spleef.
 */
public class GameListener implements Listener {

    private final PizzaSpleefPlugin plugin;

    public GameListener(PizzaSpleefPlugin plugin) {
        this.plugin = plugin;
    }

    /**
     * Handle block breaking in the arena.
     */
    @EventHandler(priority = EventPriority.HIGH)
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        GameManager gameManager = plugin.getGameManager();

        // Check if player is in the game
        if (!gameManager.isPlayerInGame(player.getUniqueId())) {
            return;
        }

        // Only allow breaking during active game
        if (gameManager.getGameState() != GameManager.GameState.RUNNING) {
            event.setCancelled(true);
            return;
        }

        Location blockLoc = event.getBlock().getLocation();
        ArenaManager arenaManager = plugin.getArenaManager();

        // Check if block is in arena
        if (!arenaManager.isInArena(blockLoc)) {
            event.setCancelled(true);
            return;
        }

        // Check if it's a pizza block
        Material material = event.getBlock().getType();
        if (!arenaManager.isPizzaBlock(material)) {
            event.setCancelled(true);
            return;
        }

        // Check for golden egg
        if (material == Material.GOLD_BLOCK) {
            Location goldenEggLoc = gameManager.getGoldenEggLocation();
            if (goldenEggLoc != null && blockLoc.equals(goldenEggLoc)) {
                gameManager.handleGoldenEggMined(player);
            }
        }

        // Check for topping effects
        ToppingEffect topping = arenaManager.getToppingAt(blockLoc);
        if (topping != null) {
            gameManager.applyToppingEffect(player, topping);
        }

        // Don't drop items
        event.setDropItems(false);

        // Track stats
        var playerData = gameManager.getPlayerData(player.getUniqueId());
        if (playerData != null) {
            playerData.incrementBlocksDestroyed();
        }
    }

    /**
     * Handle player falling into void.
     */
    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        GameManager gameManager = plugin.getGameManager();

        // Check if player is in the game
        if (!gameManager.isPlayerInGame(player.getUniqueId())) {
            return;
        }

        // Only check during active game
        if (gameManager.getGameState() != GameManager.GameState.RUNNING) {
            return;
        }

        // Check if player is in the game world
        if (!player.getWorld().getName().equals(plugin.getWorldName())) {
            return;
        }

        // Check void level
        int voidLevel = plugin.getConfig().getInt("arena.void-level", 50);
        if (player.getLocation().getY() < voidLevel) {
            gameManager.handlePlayerDeath(player);
        }
    }

    /**
     * Handle player damage in the game world.
     */
    @EventHandler
    public void onEntityDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }

        // Check if in game world
        if (!player.getWorld().getName().equals(plugin.getWorldName())) {
            return;
        }

        GameManager gameManager = plugin.getGameManager();

        // Cancel damage if in queue/waiting
        if (gameManager.isPlayerInGame(player.getUniqueId()) &&
                gameManager.getGameState() != GameManager.GameState.RUNNING) {
            event.setCancelled(true);
            return;
        }

        // Cancel void damage (we handle it ourselves)
        if (event.getCause() == EntityDamageEvent.DamageCause.VOID) {
            event.setCancelled(true);
        }
    }

    /**
     * Handle hunger in the game world.
     */
    @EventHandler
    public void onFoodLevelChange(FoodLevelChangeEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }

        // Check if in game world
        if (!player.getWorld().getName().equals(plugin.getWorldName())) {
            return;
        }

        // Cancel hunger loss
        if (plugin.getGameManager().isPlayerInGame(player.getUniqueId())) {
            event.setCancelled(true);
        }
    }

    /**
     * Handle player disconnecting.
     */
    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        GameManager gameManager = plugin.getGameManager();

        // Remove from game if they were playing
        if (gameManager.isPlayerInGame(player.getUniqueId())) {
            gameManager.leaveQueue(player);
        }
    }
}
