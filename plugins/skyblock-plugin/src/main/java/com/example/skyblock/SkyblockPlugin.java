package com.example.skyblock;

import com.example.skyblock.commands.IslandCommand;
import com.example.skyblock.listeners.SkyblockListener;
import org.bukkit.Bukkit;
import org.bukkit.GameRule;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Main plugin class for the Skyblock system.
 * Manages island creation, challenges, and the void world.
 */
public class SkyblockPlugin extends JavaPlugin {

    private static SkyblockPlugin instance;
    private IslandManager islandManager;
    private ChallengeManager challengeManager;
    private String skyblockWorldName;
    private World skyblockWorld;

    @Override
    public void onEnable() {
        instance = this;

        // Save default config
        saveDefaultConfig();

        // Load configuration
        skyblockWorldName = getConfig().getString("world-name", "skyblock");

        // Create/load the skyblock void world
        createSkyblockWorld();

        // Initialize managers
        islandManager = new IslandManager(this);
        challengeManager = new ChallengeManager(this);

        // Register listeners
        getServer().getPluginManager().registerEvents(new SkyblockListener(this), this);

        // Register commands
        IslandCommand islandCommand = new IslandCommand(this);
        getCommand("island").setExecutor(islandCommand);
        getCommand("island").setTabCompleter(islandCommand);
        getCommand("challenges").setExecutor(islandCommand);

        getLogger().info("SkyblockPlugin has been enabled!");
        getLogger().info("Skyblock world: " + skyblockWorldName);
        getLogger().info("Islands loaded: " + islandManager.getIslandCount());
    }

    @Override
    public void onDisable() {
        // Save all island data
        if (islandManager != null) {
            islandManager.saveAllIslands();
        }
        getLogger().info("SkyblockPlugin has been disabled!");
    }

    /**
     * Create or load the skyblock void world.
     */
    private void createSkyblockWorld() {
        skyblockWorld = Bukkit.getWorld(skyblockWorldName);
        if (skyblockWorld == null) {
            getLogger().info("Creating skyblock void world: " + skyblockWorldName);
            WorldCreator creator = new WorldCreator(skyblockWorldName);
            creator.generator(new VoidWorldGenerator());
            creator.environment(World.Environment.NORMAL);
            skyblockWorld = creator.createWorld();
            if (skyblockWorld != null) {
                skyblockWorld.setSpawnLocation(0, 100, 0);
                // Disable weather cycle for cleaner experience
                skyblockWorld.setGameRule(GameRule.DO_DAYLIGHT_CYCLE, true);
                skyblockWorld.setGameRule(GameRule.DO_WEATHER_CYCLE, false);
                skyblockWorld.setStorm(false);
                skyblockWorld.setThundering(false);
            }
        }
    }

    /**
     * Get the singleton instance.
     */
    public static SkyblockPlugin getInstance() {
        return instance;
    }

    /**
     * Get the island manager.
     */
    public IslandManager getIslandManager() {
        return islandManager;
    }

    /**
     * Get the challenge manager.
     */
    public ChallengeManager getChallengeManager() {
        return challengeManager;
    }

    /**
     * Get the skyblock world name.
     */
    public String getSkyblockWorldName() {
        return skyblockWorldName;
    }

    /**
     * Get the skyblock world object.
     */
    public World getSkyblockWorld() {
        return skyblockWorld;
    }
}
