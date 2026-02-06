package com.example.pizzaspleef.commands;

import com.example.pizzaspleef.GameManager;
import com.example.pizzaspleef.PizzaSpleefPlugin;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Handles all Pizza Spleef commands.
 */
public class PizzaSpleefCommand implements CommandExecutor, TabCompleter {

    private final PizzaSpleefPlugin plugin;
    private static final List<String> SUBCOMMANDS = Arrays.asList("join", "leave", "start", "stop", "setspawn", "status");
    private static final List<String> ADMIN_SUBCOMMANDS = Arrays.asList("start", "stop", "setspawn");

    public PizzaSpleefCommand(PizzaSpleefPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(ChatColor.RED + "This command can only be used by players!");
            return true;
        }

        if (args.length == 0) {
            sendHelp(player);
            return true;
        }

        String subCommand = args[0].toLowerCase();

        switch (subCommand) {
            case "join" -> handleJoin(player);
            case "leave" -> handleLeave(player);
            case "start" -> handleStart(player);
            case "stop" -> handleStop(player);
            case "setspawn" -> handleSetSpawn(player);
            case "status" -> handleStatus(player);
            default -> sendHelp(player);
        }

        return true;
    }

    private void handleJoin(Player player) {
        if (!player.hasPermission("pizzaspleef.play")) {
            player.sendMessage(ChatColor.RED + "You don't have permission to play Pizza Spleef!");
            return;
        }
        plugin.getGameManager().joinQueue(player);
    }

    private void handleLeave(Player player) {
        plugin.getGameManager().leaveQueue(player);
    }

    private void handleStart(Player player) {
        if (!player.hasPermission("pizzaspleef.admin")) {
            player.sendMessage(ChatColor.RED + "You don't have permission to start games!");
            return;
        }

        GameManager gameManager = plugin.getGameManager();
        if (gameManager.getGameState() == GameManager.GameState.RUNNING) {
            player.sendMessage(ChatColor.RED + "A game is already running!");
            return;
        }

        if (gameManager.getQueueSize() < 1) {
            player.sendMessage(ChatColor.RED + "No players in queue!");
            return;
        }

        gameManager.startGame();
        player.sendMessage(ChatColor.GREEN + "Game force-started!");
    }

    private void handleStop(Player player) {
        if (!player.hasPermission("pizzaspleef.admin")) {
            player.sendMessage(ChatColor.RED + "You don't have permission to stop games!");
            return;
        }

        GameManager gameManager = plugin.getGameManager();
        if (gameManager.getGameState() == GameManager.GameState.WAITING) {
            player.sendMessage(ChatColor.RED + "No game is currently running!");
            return;
        }

        gameManager.stopGame(false);
        player.sendMessage(ChatColor.GREEN + "Game stopped!");
    }

    private void handleSetSpawn(Player player) {
        if (!player.hasPermission("pizzaspleef.admin")) {
            player.sendMessage(ChatColor.RED + "You don't have permission to set spawn!");
            return;
        }

        Location loc = player.getLocation();
        plugin.getConfig().set("spawn.x", loc.getX());
        plugin.getConfig().set("spawn.y", loc.getY());
        plugin.getConfig().set("spawn.z", loc.getZ());
        plugin.getConfig().set("spawn.yaw", loc.getYaw());
        plugin.getConfig().set("spawn.pitch", loc.getPitch());
        plugin.saveConfig();

        player.sendMessage(ChatColor.GREEN + "Pizza Spleef spawn point set!");
    }

    private void handleStatus(Player player) {
        GameManager gameManager = plugin.getGameManager();
        GameManager.GameState state = gameManager.getGameState();

        player.sendMessage(ChatColor.GOLD + "=== Pizza Spleef Status ===");
        player.sendMessage(ChatColor.YELLOW + "State: " + ChatColor.WHITE + state.name());
        player.sendMessage(ChatColor.YELLOW + "Queue: " + ChatColor.WHITE + gameManager.getQueueSize() + " players");

        if (state == GameManager.GameState.RUNNING) {
            player.sendMessage(ChatColor.YELLOW + "Alive: " + ChatColor.WHITE + gameManager.getAlivePlayerCount() + " players");
            player.sendMessage(ChatColor.YELLOW + "Golden Egg: " + ChatColor.WHITE +
                    (gameManager.isGoldenEggSpawned() ? "Spawned" : "Not spawned"));
        }
    }

    private void sendHelp(Player player) {
        player.sendMessage(ChatColor.GOLD + "=== Pizza Spleef Commands ===");
        player.sendMessage(ChatColor.YELLOW + "/pizzaspleef join " + ChatColor.GRAY + "- Join the game queue");
        player.sendMessage(ChatColor.YELLOW + "/pizzaspleef leave " + ChatColor.GRAY + "- Leave the game/queue");
        player.sendMessage(ChatColor.YELLOW + "/pizzaspleef status " + ChatColor.GRAY + "- View game status");

        if (player.hasPermission("pizzaspleef.admin")) {
            player.sendMessage(ChatColor.RED + "Admin Commands:");
            player.sendMessage(ChatColor.YELLOW + "/pizzaspleef start " + ChatColor.GRAY + "- Force start the game");
            player.sendMessage(ChatColor.YELLOW + "/pizzaspleef stop " + ChatColor.GRAY + "- Force stop the game");
            player.sendMessage(ChatColor.YELLOW + "/pizzaspleef setspawn " + ChatColor.GRAY + "- Set waiting spawn");
        }
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            String partial = args[0].toLowerCase();
            for (String sub : SUBCOMMANDS) {
                if (sub.startsWith(partial)) {
                    // Only show admin commands to admins
                    if (ADMIN_SUBCOMMANDS.contains(sub) && !sender.hasPermission("pizzaspleef.admin")) {
                        continue;
                    }
                    completions.add(sub);
                }
            }
        }

        return completions;
    }
}
