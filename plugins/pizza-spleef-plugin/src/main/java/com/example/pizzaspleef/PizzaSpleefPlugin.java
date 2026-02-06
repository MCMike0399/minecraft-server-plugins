package com.example.pizzaspleef;

import com.example.pizzaspleef.commands.PizzaSpleefCommand;
import com.example.pizzaspleef.listeners.GameListener;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.WorldType;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Main plugin class for Pizza Spleef minigame.
 * A spleef variant where players battle on a giant pizza arena
 * with special topping power-ups.
 */
public class PizzaSpleefPlugin extends JavaPlugin {

    private static PizzaSpleefPlugin instance;
    private GameManager gameManager;
    private ArenaManager arenaManager;
    private String worldName;

    @Override
    public void onEnable() {
        instance = this;

        // Save default config
        saveDefaultConfig();

        // Load configuration
        worldName = getConfig().getString("world-name", "pizzaspleef");

        // Create or load the pizza spleef world
        createWorld();

        // Initialize managers
        arenaManager = new ArenaManager(this);
        gameManager = new GameManager(this);

        // Register listeners
        getServer().getPluginManager().registerEvents(new GameListener(this), this);

        // Register commands
        PizzaSpleefCommand commandExecutor = new PizzaSpleefCommand(this);
        getCommand("pizzaspleef").setExecutor(commandExecutor);
        getCommand("pizzaspleef").setTabCompleter(commandExecutor);

        getLogger().info("PizzaSpleefPlugin has been enabled!");
        getLogger().info("World: " + worldName);
    }

    @Override
    public void onDisable() {
        // Stop any running game
        if (gameManager != null && gameManager.isGameRunning()) {
            gameManager.stopGame(true);
        }

        getLogger().info("PizzaSpleefPlugin has been disabled!");
    }

    /**
     * Create the pizza spleef world if it doesn't exist.
     */
    private void createWorld() {
        World world = Bukkit.getWorld(worldName);
        if (world == null) {
            getLogger().info("Creating Pizza Spleef world: " + worldName);
            WorldCreator creator = new WorldCreator(worldName);
            creator.type(WorldType.FLAT);
            creator.generatorSettings("{\"layers\": [{\"block\": \"air\", \"height\": 1}], \"biome\": \"plains\"}");
            creator.generateStructures(false);
            world = creator.createWorld();
            if (world != null) {
                world.setSpawnLocation(0, 100, 0);
                getLogger().info("Pizza Spleef world created successfully!");
            }
        }
    }

    /**
     * Get the singleton instance of the plugin.
     */
    public static PizzaSpleefPlugin getInstance() {
        return instance;
    }

    /**
     * Get the game manager.
     */
    public GameManager getGameManager() {
        return gameManager;
    }

    /**
     * Get the arena manager.
     */
    public ArenaManager getArenaManager() {
        return arenaManager;
    }

    /**
     * Get the pizza spleef world name.
     */
    public String getWorldName() {
        return worldName;
    }

    /**
     * Get the pizza spleef world.
     */
    public World getGameWorld() {
        return Bukkit.getWorld(worldName);
    }
}
