package com.example.myplugin;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Main plugin class for MyCustomPlugin.
 * This is the entry point for your Minecraft plugin.
 */
public class MyCustomPlugin extends JavaPlugin implements Listener {

    @Override
    public void onEnable() {
        // Save default config if it doesn't exist
        saveDefaultConfig();
        
        // Register event listeners
        getServer().getPluginManager().registerEvents(this, this);
        
        // Log plugin enabled message
        getLogger().info("MyCustomPlugin has been enabled!");
        getLogger().info("Version: " + getDescription().getVersion());
    }

    @Override
    public void onDisable() {
        getLogger().info("MyCustomPlugin has been disabled!");
    }

    /**
     * Handle player join events
     */
    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        String welcomeMessage = getConfig().getString("welcome-message", "Welcome to the server!");
        player.sendMessage(ChatColor.GREEN + welcomeMessage);
    }

    /**
     * Handle commands
     */
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (command.getName().equalsIgnoreCase("hello")) {
            if (sender instanceof Player) {
                Player player = (Player) sender;
                player.sendMessage(ChatColor.GOLD + "Hello, " + player.getName() + "!");
            } else {
                sender.sendMessage("Hello from the console!");
            }
            return true;
        }
        
        if (command.getName().equalsIgnoreCase("mycustom")) {
            if (args.length == 0) {
                sender.sendMessage(ChatColor.YELLOW + "MyCustomPlugin v" + getDescription().getVersion());
                sender.sendMessage(ChatColor.YELLOW + "Commands: /hello, /mycustom reload");
                return true;
            }
            
            if (args[0].equalsIgnoreCase("reload")) {
                if (!sender.hasPermission("mycustomplugin.reload")) {
                    sender.sendMessage(ChatColor.RED + "You don't have permission to do that!");
                    return true;
                }
                reloadConfig();
                sender.sendMessage(ChatColor.GREEN + "Configuration reloaded!");
                return true;
            }
        }
        
        return false;
    }
}
