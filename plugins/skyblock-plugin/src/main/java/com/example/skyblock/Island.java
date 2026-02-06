package com.example.skyblock;

import org.bukkit.Location;
import org.bukkit.World;

import java.util.UUID;

/**
 * Data model representing a player's skyblock island.
 */
public class Island {

    private final UUID ownerUUID;
    private final String ownerName;
    private final int islandIndex;
    private final int centerX;
    private final int centerZ;
    private long createdAt;
    private boolean resettable;

    /**
     * Create a new island.
     *
     * @param ownerUUID   The UUID of the island owner
     * @param ownerName   The name of the island owner
     * @param islandIndex The index of this island on the grid
     * @param spacing     The spacing between islands
     */
    public Island(UUID ownerUUID, String ownerName, int islandIndex, int spacing) {
        this.ownerUUID = ownerUUID;
        this.ownerName = ownerName;
        this.islandIndex = islandIndex;
        this.createdAt = System.currentTimeMillis();
        this.resettable = true;

        // Calculate island center position on grid
        int gridWidth = 100; // 100 islands per row
        this.centerX = (islandIndex % gridWidth) * spacing;
        this.centerZ = (islandIndex / gridWidth) * spacing;
    }

    /**
     * Create an island from saved data.
     */
    public Island(UUID ownerUUID, String ownerName, int islandIndex, int centerX, int centerZ, long createdAt) {
        this.ownerUUID = ownerUUID;
        this.ownerName = ownerName;
        this.islandIndex = islandIndex;
        this.centerX = centerX;
        this.centerZ = centerZ;
        this.createdAt = createdAt;
        this.resettable = true;
    }

    /**
     * Get the home/spawn location for this island.
     */
    public Location getHomeLocation(World world) {
        return new Location(world, centerX + 0.5, 101, centerZ + 0.5);
    }

    public UUID getOwnerUUID() {
        return ownerUUID;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public int getIslandIndex() {
        return islandIndex;
    }

    public int getCenterX() {
        return centerX;
    }

    public int getCenterZ() {
        return centerZ;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public boolean isResettable() {
        return resettable;
    }

    public void setResettable(boolean resettable) {
        this.resettable = resettable;
    }
}
