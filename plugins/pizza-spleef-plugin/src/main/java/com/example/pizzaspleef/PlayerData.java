package com.example.pizzaspleef;

import java.util.UUID;

/**
 * Stores player data during a Pizza Spleef game.
 */
public class PlayerData {

    private final UUID playerId;
    private final String playerName;
    private int lives;
    private int blocksDestroyed;
    private int toppingsCollected;
    private boolean eliminated;
    private boolean hasGoldenEgg;
    private long goldenEggTime;

    public PlayerData(UUID playerId, String playerName, int startingLives) {
        this.playerId = playerId;
        this.playerName = playerName;
        this.lives = startingLives;
        this.blocksDestroyed = 0;
        this.toppingsCollected = 0;
        this.eliminated = false;
        this.hasGoldenEgg = false;
        this.goldenEggTime = 0;
    }

    public UUID getPlayerId() {
        return playerId;
    }

    public String getPlayerName() {
        return playerName;
    }

    public int getLives() {
        return lives;
    }

    public void setLives(int lives) {
        this.lives = lives;
    }

    public void loseLife() {
        this.lives--;
        if (this.lives <= 0) {
            this.eliminated = true;
        }
    }

    public int getBlocksDestroyed() {
        return blocksDestroyed;
    }

    public void incrementBlocksDestroyed() {
        this.blocksDestroyed++;
    }

    public int getToppingsCollected() {
        return toppingsCollected;
    }

    public void incrementToppingsCollected() {
        this.toppingsCollected++;
    }

    public boolean isEliminated() {
        return eliminated;
    }

    public void setEliminated(boolean eliminated) {
        this.eliminated = eliminated;
    }

    public boolean hasGoldenEgg() {
        return hasGoldenEgg;
    }

    public void setHasGoldenEgg(boolean hasGoldenEgg) {
        this.hasGoldenEgg = hasGoldenEgg;
        if (hasGoldenEgg) {
            this.goldenEggTime = System.currentTimeMillis();
        }
    }

    public long getGoldenEggTime() {
        return goldenEggTime;
    }

    /**
     * Check if enough time has passed since getting the golden egg to win.
     */
    public boolean hasWonByGoldenEgg(int winTimeSeconds) {
        if (!hasGoldenEgg) return false;
        long elapsed = System.currentTimeMillis() - goldenEggTime;
        return elapsed >= (winTimeSeconds * 1000L);
    }
}
