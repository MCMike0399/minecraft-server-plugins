package com.example.skyblock;

import org.bukkit.World;
import org.bukkit.generator.ChunkGenerator;

import java.util.Random;

/**
 * A chunk generator that creates a completely empty (void) world.
 * Used for the Skyblock world where islands are placed programmatically.
 */
public class VoidWorldGenerator extends ChunkGenerator {

    /**
     * Generate empty chunk data - no blocks at all.
     * This creates a void world perfect for skyblock islands.
     */
    @Override
    public ChunkData generateChunkData(World world, Random random, int x, int z, BiomeGrid biome) {
        return createChunkData(world);
    }

    /**
     * Disable spawn location fixing - we don't need a safe spawn
     * since players will be teleported to their islands.
     */
    @Override
    public boolean canSpawn(World world, int x, int z) {
        return true;
    }
}
