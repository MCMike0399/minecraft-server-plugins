package com.example.skyblock;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.io.File;
import java.io.IOException;
import java.util.*;

/**
 * Manages skyblock challenges - tasks players can complete for rewards.
 * Challenges are defined in config.yml and progress is stored per-player.
 */
public class ChallengeManager {

    private final SkyblockPlugin plugin;
    private final Map<String, Challenge> challenges;
    private final Map<UUID, Map<String, Boolean>> playerProgress;
    private final File progressFolder;

    public ChallengeManager(SkyblockPlugin plugin) {
        this.plugin = plugin;
        this.challenges = new LinkedHashMap<>();
        this.playerProgress = new HashMap<>();
        this.progressFolder = new File(plugin.getDataFolder(), "progress");

        if (!progressFolder.exists()) {
            progressFolder.mkdirs();
        }

        loadChallenges();
    }

    /**
     * Load challenges from config.yml.
     */
    private void loadChallenges() {
        ConfigurationSection section = plugin.getConfig().getConfigurationSection("challenges");
        if (section == null) {
            plugin.getLogger().warning("No challenges configured in config.yml!");
            return;
        }

        for (String key : section.getKeys(false)) {
            ConfigurationSection challengeSection = section.getConfigurationSection(key);
            if (challengeSection == null) continue;

            String description = challengeSection.getString("description", "No description");
            String materialName = challengeSection.getString("material", "DIRT");
            int amount = challengeSection.getInt("amount", 1);
            int reward = challengeSection.getInt("reward", 0);

            Material material;
            try {
                material = Material.valueOf(materialName.toUpperCase());
            } catch (IllegalArgumentException e) {
                plugin.getLogger().warning("Invalid material '" + materialName + "' for challenge: " + key);
                continue;
            }

            challenges.put(key, new Challenge(key, description, material, amount, reward));
        }

        plugin.getLogger().info("Loaded " + challenges.size() + " challenges.");
    }

    /**
     * Attempt to complete a challenge for a player.
     * Checks if they have the required items in their inventory.
     *
     * @return true if the challenge was completed
     */
    public boolean attemptChallenge(Player player, String challengeId) {
        Challenge challenge = challenges.get(challengeId);
        if (challenge == null) {
            player.sendMessage(ChatColor.RED + "Unknown challenge: " + challengeId);
            return false;
        }

        // Check if already completed
        if (isChallengeCompleted(player.getUniqueId(), challengeId)) {
            player.sendMessage(ChatColor.YELLOW + "You have already completed this challenge!");
            return false;
        }

        // Check if player has required items
        if (!player.getInventory().containsAtLeast(
                new ItemStack(challenge.getMaterial()), challenge.getAmount())) {
            player.sendMessage(ChatColor.RED + "You need " + challenge.getAmount() + "x "
                    + formatMaterialName(challenge.getMaterial()) + " to complete this challenge!");
            return false;
        }

        // Remove items from inventory
        player.getInventory().removeItem(new ItemStack(challenge.getMaterial(), challenge.getAmount()));

        // Mark as completed
        markChallengeCompleted(player.getUniqueId(), challengeId);

        // Give reward (experience)
        if (challenge.getReward() > 0) {
            player.giveExp(challenge.getReward());
        }

        player.sendMessage(ChatColor.GREEN + "Challenge completed: " + ChatColor.BOLD + challenge.getDescription());
        if (challenge.getReward() > 0) {
            player.sendMessage(ChatColor.GOLD + "Reward: " + challenge.getReward() + " XP");
        }

        // Save progress
        savePlayerProgress(player.getUniqueId());
        return true;
    }

    /**
     * Display the challenges list to a player.
     */
    public void showChallenges(Player player) {
        player.sendMessage(ChatColor.GOLD + "" + ChatColor.BOLD + "=== Skyblock Challenges ===");
        player.sendMessage("");

        if (challenges.isEmpty()) {
            player.sendMessage(ChatColor.GRAY + "No challenges available.");
            return;
        }

        for (Challenge challenge : challenges.values()) {
            boolean completed = isChallengeCompleted(player.getUniqueId(), challenge.getId());
            String status = completed
                    ? ChatColor.GREEN + "[COMPLETED] "
                    : ChatColor.RED + "[INCOMPLETE] ";

            player.sendMessage(status + ChatColor.WHITE + challenge.getDescription());
            player.sendMessage(ChatColor.GRAY + "  Requires: " + challenge.getAmount() + "x "
                    + formatMaterialName(challenge.getMaterial())
                    + ChatColor.GRAY + " | Reward: " + ChatColor.GOLD + challenge.getReward() + " XP");
            player.sendMessage(ChatColor.GRAY + "  Complete with: " + ChatColor.YELLOW + "/island challenge " + challenge.getId());
        }
    }

    /**
     * Check if a player has completed a specific challenge.
     */
    public boolean isChallengeCompleted(UUID playerUUID, String challengeId) {
        Map<String, Boolean> progress = playerProgress.get(playerUUID);
        if (progress == null) {
            loadPlayerProgress(playerUUID);
            progress = playerProgress.get(playerUUID);
        }
        return progress != null && progress.getOrDefault(challengeId, false);
    }

    /**
     * Mark a challenge as completed for a player.
     */
    private void markChallengeCompleted(UUID playerUUID, String challengeId) {
        playerProgress.computeIfAbsent(playerUUID, k -> new HashMap<>()).put(challengeId, true);
    }

    /**
     * Load a player's challenge progress from file.
     */
    public void loadPlayerProgress(UUID playerUUID) {
        File file = new File(progressFolder, playerUUID.toString() + ".yml");
        if (!file.exists()) {
            playerProgress.put(playerUUID, new HashMap<>());
            return;
        }

        FileConfiguration config = YamlConfiguration.loadConfiguration(file);
        Map<String, Boolean> progress = new HashMap<>();

        ConfigurationSection section = config.getConfigurationSection("completed");
        if (section != null) {
            for (String key : section.getKeys(false)) {
                progress.put(key, section.getBoolean(key, false));
            }
        }

        playerProgress.put(playerUUID, progress);
    }

    /**
     * Save a player's challenge progress to file.
     */
    public void savePlayerProgress(UUID playerUUID) {
        Map<String, Boolean> progress = playerProgress.get(playerUUID);
        if (progress == null) return;

        File file = new File(progressFolder, playerUUID.toString() + ".yml");
        FileConfiguration config = new YamlConfiguration();

        for (Map.Entry<String, Boolean> entry : progress.entrySet()) {
            config.set("completed." + entry.getKey(), entry.getValue());
        }

        try {
            config.save(file);
        } catch (IOException e) {
            plugin.getLogger().severe("Failed to save progress for " + playerUUID + ": " + e.getMessage());
        }
    }

    /**
     * Get all loaded challenges.
     */
    public Map<String, Challenge> getChallenges() {
        return Collections.unmodifiableMap(challenges);
    }

    /**
     * Format a material name for display (e.g., OAK_LOG -> Oak Log).
     */
    private String formatMaterialName(Material material) {
        String name = material.name().replace('_', ' ').toLowerCase();
        String[] words = name.split(" ");
        StringBuilder formatted = new StringBuilder();
        for (String word : words) {
            formatted.append(Character.toUpperCase(word.charAt(0)))
                    .append(word.substring(1))
                    .append(" ");
        }
        return formatted.toString().trim();
    }

    /**
     * Inner class representing a challenge definition.
     */
    public static class Challenge {
        private final String id;
        private final String description;
        private final Material material;
        private final int amount;
        private final int reward;

        public Challenge(String id, String description, Material material, int amount, int reward) {
            this.id = id;
            this.description = description;
            this.material = material;
            this.amount = amount;
            this.reward = reward;
        }

        public String getId() { return id; }
        public String getDescription() { return description; }
        public Material getMaterial() { return material; }
        public int getAmount() { return amount; }
        public int getReward() { return reward; }
    }
}
