package com.example.skyblock;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.TreeType;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Manages island creation, loading, saving, and deletion.
 * Islands are stored as YAML files in the plugin's data folder.
 */
public class IslandManager {

    private final SkyblockPlugin plugin;
    private final Map<UUID, Island> islands;
    private final File islandsFolder;
    private int nextIslandIndex;
    private final int islandSpacing;

    public IslandManager(SkyblockPlugin plugin) {
        this.plugin = plugin;
        this.islands = new HashMap<>();
        this.islandsFolder = new File(plugin.getDataFolder(), "islands");
        this.islandSpacing = plugin.getConfig().getInt("island-spacing", 500);
        this.nextIslandIndex = 0;

        // Create islands folder if needed
        if (!islandsFolder.exists()) {
            islandsFolder.mkdirs();
        }

        // Load existing islands
        loadAllIslands();
    }

    /**
     * Create a new island for a player.
     *
     * @return true if the island was created successfully
     */
    public boolean createIsland(Player player) {
        UUID playerUUID = player.getUniqueId();

        // Check if player already has an island
        if (islands.containsKey(playerUUID)) {
            return false;
        }

        // Create island data
        Island island = new Island(playerUUID, player.getName(), nextIslandIndex, islandSpacing);
        nextIslandIndex++;

        // Build the starter island in the world
        World world = plugin.getSkyblockWorld();
        if (world == null) {
            plugin.getLogger().severe("Skyblock world is null! Cannot create island.");
            return false;
        }

        buildStarterIsland(world, island.getCenterX(), island.getCenterZ());

        // Store and save the island
        islands.put(playerUUID, island);
        saveIsland(island);

        // Save the next index
        saveNextIndex();

        // Teleport player to their new island
        player.teleport(island.getHomeLocation(world));
        player.setFallDistance(0);

        return true;
    }

    /**
     * Build the starter island at the given coordinates.
     * Creates a small grass platform with a tree and chest.
     */
    private void buildStarterIsland(World world, int centerX, int centerZ) {
        int baseY = 100;

        // Build 5x5 grass platform with dirt below
        for (int x = centerX - 2; x <= centerX + 2; x++) {
            for (int z = centerZ - 2; z <= centerZ + 2; z++) {
                world.getBlockAt(x, baseY, z).setType(Material.GRASS_BLOCK);
                world.getBlockAt(x, baseY - 1, z).setType(Material.DIRT);
                world.getBlockAt(x, baseY - 2, z).setType(Material.DIRT);
            }
        }

        // Add bedrock at the very bottom center
        world.getBlockAt(centerX, baseY - 3, centerZ).setType(Material.BEDROCK);

        // Place a chest with starter items
        Block chestBlock = world.getBlockAt(centerX + 1, baseY + 1, centerZ);
        chestBlock.setType(Material.CHEST);

        // Fill chest with starter items
        if (chestBlock.getState() instanceof Chest chest) {
            Inventory chestInv = chest.getInventory();
            List<String> starterItems = plugin.getConfig().getStringList("starter-items");
            for (String itemName : starterItems) {
                try {
                    Material material = Material.valueOf(itemName.toUpperCase());
                    chestInv.addItem(new ItemStack(material, 1));
                } catch (IllegalArgumentException e) {
                    plugin.getLogger().warning("Invalid starter item: " + itemName);
                }
            }
            // Always add some basics
            chestInv.addItem(new ItemStack(Material.WATER_BUCKET, 1));
            chest.update();
        }

        // Try to generate an oak tree
        Location treeLocation = new Location(world, centerX - 1, baseY + 1, centerZ - 1);
        boolean treeGenerated = false;
        try {
            treeGenerated = world.generateTree(treeLocation, TreeType.TREE);
        } catch (Exception e) {
            // generateTree may not be supported in all environments (e.g., testing)
            plugin.getLogger().fine("Tree generation not supported, using manual placement.");
        }
        if (!treeGenerated) {
            // Manually place a small tree if generation fails
            world.getBlockAt(centerX - 1, baseY + 1, centerZ - 1).setType(Material.OAK_LOG);
            world.getBlockAt(centerX - 1, baseY + 2, centerZ - 1).setType(Material.OAK_LOG);
            world.getBlockAt(centerX - 1, baseY + 3, centerZ - 1).setType(Material.OAK_LOG);
            world.getBlockAt(centerX - 1, baseY + 4, centerZ - 1).setType(Material.OAK_LEAVES);
            world.getBlockAt(centerX, baseY + 4, centerZ - 1).setType(Material.OAK_LEAVES);
            world.getBlockAt(centerX - 2, baseY + 4, centerZ - 1).setType(Material.OAK_LEAVES);
            world.getBlockAt(centerX - 1, baseY + 4, centerZ).setType(Material.OAK_LEAVES);
            world.getBlockAt(centerX - 1, baseY + 4, centerZ - 2).setType(Material.OAK_LEAVES);
        }
    }

    /**
     * Reset a player's island (delete and recreate).
     */
    public boolean resetIsland(Player player) {
        UUID playerUUID = player.getUniqueId();
        Island oldIsland = islands.get(playerUUID);

        if (oldIsland == null) {
            return false;
        }

        World world = plugin.getSkyblockWorld();
        if (world == null) {
            return false;
        }

        // Clear the old island area
        clearIslandArea(world, oldIsland.getCenterX(), oldIsland.getCenterZ());

        // Rebuild the starter island at the same location
        buildStarterIsland(world, oldIsland.getCenterX(), oldIsland.getCenterZ());

        // Update creation time
        oldIsland.setCreatedAt(System.currentTimeMillis());
        saveIsland(oldIsland);

        // Teleport player to their island
        player.teleport(oldIsland.getHomeLocation(world));
        player.setFallDistance(0);

        return true;
    }

    /**
     * Clear blocks in the island area for reset.
     */
    private void clearIslandArea(World world, int centerX, int centerZ) {
        int radius = 25; // Clear a 50x50 area
        int maxY = world.getMaxHeight() - 1;
        int minY = world.getMinHeight();
        for (int x = centerX - radius; x <= centerX + radius; x++) {
            for (int z = centerZ - radius; z <= centerZ + radius; z++) {
                for (int y = minY; y <= maxY; y++) {
                    Block block = world.getBlockAt(x, y, z);
                    if (block.getType() != Material.AIR) {
                        block.setType(Material.AIR);
                    }
                }
            }
        }
    }

    /**
     * Get a player's island.
     */
    public Island getIsland(UUID playerUUID) {
        return islands.get(playerUUID);
    }

    /**
     * Check if a player has an island.
     */
    public boolean hasIsland(UUID playerUUID) {
        return islands.containsKey(playerUUID);
    }

    /**
     * Get the total number of islands.
     */
    public int getIslandCount() {
        return islands.size();
    }

    /**
     * Save a single island to YAML file.
     */
    private void saveIsland(Island island) {
        File file = new File(islandsFolder, island.getOwnerUUID().toString() + ".yml");
        FileConfiguration config = new YamlConfiguration();

        config.set("owner-uuid", island.getOwnerUUID().toString());
        config.set("owner-name", island.getOwnerName());
        config.set("island-index", island.getIslandIndex());
        config.set("center-x", island.getCenterX());
        config.set("center-z", island.getCenterZ());
        config.set("created-at", island.getCreatedAt());

        try {
            config.save(file);
        } catch (IOException e) {
            plugin.getLogger().severe("Failed to save island for " + island.getOwnerName() + ": " + e.getMessage());
        }
    }

    /**
     * Save all islands.
     */
    public void saveAllIslands() {
        for (Island island : islands.values()) {
            saveIsland(island);
        }
        saveNextIndex();
        plugin.getLogger().info("Saved " + islands.size() + " islands.");
    }

    /**
     * Load all islands from YAML files.
     */
    private void loadAllIslands() {
        File[] files = islandsFolder.listFiles((dir, name) -> name.endsWith(".yml"));
        if (files == null) return;

        for (File file : files) {
            if (file.getName().equals("index.yml")) continue;

            FileConfiguration config = YamlConfiguration.loadConfiguration(file);
            try {
                UUID ownerUUID = UUID.fromString(config.getString("owner-uuid", ""));
                String ownerName = config.getString("owner-name", "Unknown");
                int islandIndex = config.getInt("island-index", 0);
                int centerX = config.getInt("center-x", 0);
                int centerZ = config.getInt("center-z", 0);
                long createdAt = config.getLong("created-at", System.currentTimeMillis());

                Island island = new Island(ownerUUID, ownerName, islandIndex, centerX, centerZ, createdAt);
                islands.put(ownerUUID, island);

                // Track the highest index
                if (islandIndex >= nextIslandIndex) {
                    nextIslandIndex = islandIndex + 1;
                }
            } catch (Exception e) {
                plugin.getLogger().warning("Failed to load island from " + file.getName() + ": " + e.getMessage());
            }
        }

        // Also load from index file
        loadNextIndex();

        plugin.getLogger().info("Loaded " + islands.size() + " islands. Next index: " + nextIslandIndex);
    }

    /**
     * Save the next island index.
     */
    private void saveNextIndex() {
        File file = new File(islandsFolder, "index.yml");
        FileConfiguration config = new YamlConfiguration();
        config.set("next-index", nextIslandIndex);
        try {
            config.save(file);
        } catch (IOException e) {
            plugin.getLogger().severe("Failed to save island index: " + e.getMessage());
        }
    }

    /**
     * Load the next island index.
     */
    private void loadNextIndex() {
        File file = new File(islandsFolder, "index.yml");
        if (file.exists()) {
            FileConfiguration config = YamlConfiguration.loadConfiguration(file);
            int savedIndex = config.getInt("next-index", 0);
            if (savedIndex > nextIslandIndex) {
                nextIslandIndex = savedIndex;
            }
        }
    }
}
