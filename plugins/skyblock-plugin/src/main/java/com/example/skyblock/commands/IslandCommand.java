package com.example.skyblock.commands;

import com.example.skyblock.Island;
import com.example.skyblock.IslandManager;
import com.example.skyblock.SkyblockPlugin;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Handles /island and /challenges commands.
 *
 * Subcommands:
 * - /island create   - Create a new island
 * - /island home     - Teleport to your island
 * - /island reset    - Reset your island
 * - /island challenge <id> - Complete a challenge
 * - /challenges      - View all challenges
 */
public class IslandCommand implements CommandExecutor, TabCompleter {

    private final SkyblockPlugin plugin;
    private static final List<String> SUBCOMMANDS = Arrays.asList("create", "home", "reset", "challenge");

    public IslandCommand(SkyblockPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(ChatColor.RED + "This command can only be used by players!");
            return true;
        }

        // /challenges shortcut
        if (command.getName().equalsIgnoreCase("challenges")) {
            plugin.getChallengeManager().showChallenges(player);
            return true;
        }

        // /island with no args - show help
        if (args.length == 0) {
            showHelp(player);
            return true;
        }

        String subCommand = args[0].toLowerCase();

        switch (subCommand) {
            case "create" -> handleCreate(player);
            case "home" -> handleHome(player);
            case "reset" -> handleReset(player);
            case "challenge" -> {
                if (args.length < 2) {
                    player.sendMessage(ChatColor.RED + "Usage: /island challenge <challenge-id>");
                    player.sendMessage(ChatColor.GRAY + "Use /challenges to see available challenges.");
                } else {
                    handleChallenge(player, args[1]);
                }
            }
            default -> showHelp(player);
        }

        return true;
    }

    /**
     * Handle /island create
     */
    private void handleCreate(Player player) {
        IslandManager manager = plugin.getIslandManager();

        if (manager.hasIsland(player.getUniqueId())) {
            player.sendMessage(ChatColor.RED + "You already have an island!");
            player.sendMessage(ChatColor.GRAY + "Use /island home to teleport to it, or /island reset to start over.");
            return;
        }

        player.sendMessage(ChatColor.YELLOW + "Creating your island...");

        boolean success = manager.createIsland(player);
        if (success) {
            player.sendMessage(ChatColor.GREEN + "" + ChatColor.BOLD + "Island created!");
            player.sendMessage(ChatColor.GREEN + "A chest with starter items has been placed for you.");
            player.sendMessage(ChatColor.GRAY + "Use /island home to return here anytime.");
            player.sendMessage(ChatColor.GRAY + "Use /challenges to see available challenges.");
        } else {
            player.sendMessage(ChatColor.RED + "Failed to create island. Please contact an admin.");
        }
    }

    /**
     * Handle /island home
     */
    private void handleHome(Player player) {
        IslandManager manager = plugin.getIslandManager();
        Island island = manager.getIsland(player.getUniqueId());

        if (island == null) {
            player.sendMessage(ChatColor.RED + "You don't have an island!");
            player.sendMessage(ChatColor.GRAY + "Use /island create to make one.");
            return;
        }

        player.teleport(island.getHomeLocation(plugin.getSkyblockWorld()));
        player.setFallDistance(0);
        player.sendMessage(ChatColor.GREEN + "Teleported to your island!");
    }

    /**
     * Handle /island reset
     */
    private void handleReset(Player player) {
        IslandManager manager = plugin.getIslandManager();

        if (!manager.hasIsland(player.getUniqueId())) {
            player.sendMessage(ChatColor.RED + "You don't have an island to reset!");
            player.sendMessage(ChatColor.GRAY + "Use /island create to make one.");
            return;
        }

        player.sendMessage(ChatColor.YELLOW + "Resetting your island...");

        boolean success = manager.resetIsland(player);
        if (success) {
            player.sendMessage(ChatColor.GREEN + "" + ChatColor.BOLD + "Island reset!");
            player.sendMessage(ChatColor.GREEN + "Your island has been restored to its original state.");
        } else {
            player.sendMessage(ChatColor.RED + "Failed to reset island. Please contact an admin.");
        }
    }

    /**
     * Handle /island challenge <id>
     */
    private void handleChallenge(Player player, String challengeId) {
        plugin.getChallengeManager().attemptChallenge(player, challengeId);
    }

    /**
     * Show the island command help menu.
     */
    private void showHelp(Player player) {
        player.sendMessage(ChatColor.GOLD + "" + ChatColor.BOLD + "=== Skyblock Commands ===");
        player.sendMessage(ChatColor.YELLOW + "/island create " + ChatColor.GRAY + "- Create a new island");
        player.sendMessage(ChatColor.YELLOW + "/island home " + ChatColor.GRAY + "- Teleport to your island");
        player.sendMessage(ChatColor.YELLOW + "/island reset " + ChatColor.GRAY + "- Reset your island");
        player.sendMessage(ChatColor.YELLOW + "/island challenge <id> " + ChatColor.GRAY + "- Complete a challenge");
        player.sendMessage(ChatColor.YELLOW + "/challenges " + ChatColor.GRAY + "- View all challenges");
        player.sendMessage(ChatColor.YELLOW + "/lobby " + ChatColor.GRAY + "- Return to the lobby");
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (command.getName().equalsIgnoreCase("challenges")) {
            return new ArrayList<>();
        }

        if (args.length == 1) {
            return SUBCOMMANDS.stream()
                    .filter(s -> s.startsWith(args[0].toLowerCase()))
                    .collect(Collectors.toList());
        }

        if (args.length == 2 && args[0].equalsIgnoreCase("challenge")) {
            return plugin.getChallengeManager().getChallenges().keySet().stream()
                    .filter(s -> s.startsWith(args[1].toLowerCase()))
                    .collect(Collectors.toList());
        }

        return new ArrayList<>();
    }
}
