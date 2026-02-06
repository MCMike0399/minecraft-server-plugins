package com.example.pizzaspleef;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Manages the Pizza Spleef arena generation and reset.
 */
public class ArenaManager {

    private final PizzaSpleefPlugin plugin;
    private final Map<Location, Material> originalBlocks;
    private final Random random;

    // Pizza materials
    private static final Material CRUST = Material.ORANGE_TERRACOTTA;
    private static final Material CHEESE = Material.YELLOW_CONCRETE;
    private static final Material SAUCE = Material.RED_CONCRETE;

    public ArenaManager(PizzaSpleefPlugin plugin) {
        this.plugin = plugin;
        this.originalBlocks = new HashMap<>();
        this.random = new Random();
    }

    /**
     * Generate the pizza arena.
     */
    public void generateArena() {
        World world = plugin.getGameWorld();
        if (world == null) {
            plugin.getLogger().warning("Cannot generate arena: world not found!");
            return;
        }

        int centerX = plugin.getConfig().getInt("arena.center.x", 0);
        int centerY = plugin.getConfig().getInt("arena.center.y", 100);
        int centerZ = plugin.getConfig().getInt("arena.center.z", 0);
        int radius = plugin.getConfig().getInt("arena.radius", 30);
        int slices = plugin.getConfig().getInt("arena.slices", 8);

        originalBlocks.clear();

        // Generate circular pizza
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                double distance = Math.sqrt(x * x + z * z);

                if (distance <= radius) {
                    int blockX = centerX + x;
                    int blockZ = centerZ + z;
                    Block block = world.getBlockAt(blockX, centerY, blockZ);

                    // Store original block
                    originalBlocks.put(block.getLocation(), block.getType());

                    // Determine what type of block to place
                    Material material = getPizzaMaterial(x, z, distance, radius, slices);
                    block.setType(material);
                }
            }
        }

        // Generate spawn platform above
        generateSpawnPlatform(world, centerX, centerY + 10, centerZ);

        plugin.getLogger().info("Pizza arena generated! Radius: " + radius + ", Slices: " + slices);
    }

    /**
     * Determine the material for a pizza block based on position.
     */
    private Material getPizzaMaterial(int x, int z, double distance, int radius, int slices) {
        // Crust (outer ring)
        if (distance > radius - 3) {
            return CRUST;
        }

        // Calculate slice angle for slice lines
        double angle = Math.atan2(z, x);
        double sliceAngle = (2 * Math.PI) / slices;
        double normalizedAngle = (angle + Math.PI) % sliceAngle;

        // Slice divider lines (thin sauce lines)
        if (normalizedAngle < 0.1 || normalizedAngle > sliceAngle - 0.1) {
            return SAUCE;
        }

        // Random toppings (10% chance)
        if (random.nextDouble() < 0.10) {
            return getRandomTopping();
        }

        // Default cheese
        return CHEESE;
    }

    /**
     * Get a random topping material.
     */
    private Material getRandomTopping() {
        ToppingEffect[] toppings = ToppingEffect.values();
        ToppingEffect selected = toppings[random.nextInt(toppings.length)];

        return switch (selected) {
            case OLIVE -> Material.OBSIDIAN;
            case PEPPERONI -> Material.REDSTONE_BLOCK;
            case PEPPER -> Material.LIME_WOOL;
            case ONION -> Material.WHITE_STAINED_GLASS;
            case SAUSAGE -> Material.OAK_PLANKS;
            case MUSHROOM -> Material.SOUL_SAND;
        };
    }

    /**
     * Generate a spawn platform for waiting players.
     */
    private void generateSpawnPlatform(World world, int centerX, int centerY, int centerZ) {
        int platformRadius = 5;

        for (int x = -platformRadius; x <= platformRadius; x++) {
            for (int z = -platformRadius; z <= platformRadius; z++) {
                if (Math.sqrt(x * x + z * z) <= platformRadius) {
                    Block block = world.getBlockAt(centerX + x, centerY, centerZ + z);
                    originalBlocks.put(block.getLocation(), block.getType());
                    block.setType(Material.SMOOTH_STONE);
                }
            }
        }

        // Add barrier walls
        for (int x = -platformRadius - 1; x <= platformRadius + 1; x++) {
            for (int z = -platformRadius - 1; z <= platformRadius + 1; z++) {
                double dist = Math.sqrt(x * x + z * z);
                if (dist > platformRadius && dist <= platformRadius + 1) {
                    for (int y = 1; y <= 2; y++) {
                        Block block = world.getBlockAt(centerX + x, centerY + y, centerZ + z);
                        originalBlocks.put(block.getLocation(), block.getType());
                        block.setType(Material.GLASS);
                    }
                }
            }
        }
    }

    /**
     * Reset the arena to its original state.
     */
    public void resetArena() {
        World world = plugin.getGameWorld();
        if (world == null) return;

        // Clear all placed blocks
        int centerX = plugin.getConfig().getInt("arena.center.x", 0);
        int centerY = plugin.getConfig().getInt("arena.center.y", 100);
        int centerZ = plugin.getConfig().getInt("arena.center.z", 0);
        int radius = plugin.getConfig().getInt("arena.radius", 30);

        // Clear pizza area
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                if (Math.sqrt(x * x + z * z) <= radius) {
                    world.getBlockAt(centerX + x, centerY, centerZ + z).setType(Material.AIR);
                }
            }
        }

        // Clear spawn platform
        int platformY = centerY + 10;
        int platformRadius = 6;
        for (int x = -platformRadius; x <= platformRadius; x++) {
            for (int z = -platformRadius; z <= platformRadius; z++) {
                for (int y = 0; y <= 3; y++) {
                    world.getBlockAt(centerX + x, platformY + y, centerZ + z).setType(Material.AIR);
                }
            }
        }

        originalBlocks.clear();
        plugin.getLogger().info("Pizza arena reset!");
    }

    /**
     * Check if a location is within the arena.
     */
    public boolean isInArena(Location location) {
        World world = plugin.getGameWorld();
        if (world == null || !location.getWorld().equals(world)) return false;

        int centerX = plugin.getConfig().getInt("arena.center.x", 0);
        int centerY = plugin.getConfig().getInt("arena.center.y", 100);
        int centerZ = plugin.getConfig().getInt("arena.center.z", 0);
        int radius = plugin.getConfig().getInt("arena.radius", 30);

        double dx = location.getX() - centerX;
        double dz = location.getZ() - centerZ;
        double distance = Math.sqrt(dx * dx + dz * dz);

        return distance <= radius && Math.abs(location.getY() - centerY) <= 5;
    }

    /**
     * Check if a block is a topping.
     */
    public ToppingEffect getToppingAt(Location location) {
        Block block = location.getBlock();
        Material material = block.getType();

        return switch (material) {
            case OBSIDIAN -> ToppingEffect.OLIVE;
            case REDSTONE_BLOCK -> ToppingEffect.PEPPERONI;
            case LIME_WOOL -> ToppingEffect.PEPPER;
            case WHITE_STAINED_GLASS -> ToppingEffect.ONION;
            case OAK_PLANKS -> ToppingEffect.SAUSAGE;
            case SOUL_SAND -> ToppingEffect.MUSHROOM;
            default -> null;
        };
    }

    /**
     * Check if a block is part of the pizza (breakable).
     */
    public boolean isPizzaBlock(Material material) {
        return material == CHEESE || material == SAUCE || material == CRUST ||
                material == Material.OBSIDIAN || material == Material.REDSTONE_BLOCK ||
                material == Material.LIME_WOOL || material == Material.WHITE_STAINED_GLASS ||
                material == Material.OAK_PLANKS || material == Material.SOUL_SAND ||
                material == Material.GOLD_BLOCK;
    }
}
