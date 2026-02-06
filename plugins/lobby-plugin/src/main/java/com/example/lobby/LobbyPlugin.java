package com.example.lobby;

import com.example.lobby.commands.LobbyCommand;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Main plugin class for the Lobby system.
 * Manages game mode selection GUI and lobby world protection.
 */
public class LobbyPlugin extends JavaPlugin {

    private static LobbyPlugin instance;
    private GameSelectorGUI gameSelectorGUI;
    private String lobbyWorldName;

    @Override
    public void onEnable() {
        instance = this;

        // Save default config
        saveDefaultConfig();

        // Load configuration
        lobbyWorldName = getConfig().getString("lobby-world", "lobby");

        // Initialize GUI handler
        gameSelectorGUI = new GameSelectorGUI(this);

        // Register listeners
        getServer().getPluginManager().registerEvents(new LobbyListener(this), this);
        getServer().getPluginManager().registerEvents(gameSelectorGUI, this);

        // Register commands
        getCommand("lobby").setExecutor(new LobbyCommand(this));

        getLogger().info("LobbyPlugin has been enabled!");
        getLogger().info("Lobby world: " + lobbyWorldName);
    }

    @Override
    public void onDisable() {
        getLogger().info("LobbyPlugin has been disabled!");
    }

    /**
     * Get the singleton instance of the plugin.
     */
    public static LobbyPlugin getInstance() {
        return instance;
    }

    /**
     * Get the GameSelectorGUI handler.
     */
    public GameSelectorGUI getGameSelectorGUI() {
        return gameSelectorGUI;
    }

    /**
     * Get the lobby world name from config.
     */
    public String getLobbyWorldName() {
        return lobbyWorldName;
    }

    /**
     * Get the lobby world object.
     */
    public World getLobbyWorld() {
        return Bukkit.getWorld(lobbyWorldName);
    }

    /**
     * Get the lobby spawn location.
     */
    public Location getLobbySpawn() {
        World lobbyWorld = getLobbyWorld();
        if (lobbyWorld == null) {
            getLogger().warning("Lobby world '" + lobbyWorldName + "' not found! Using default world.");
            lobbyWorld = Bukkit.getWorlds().get(0);
        }
        return lobbyWorld.getSpawnLocation();
    }
}
