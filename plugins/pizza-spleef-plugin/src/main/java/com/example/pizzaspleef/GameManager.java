package com.example.pizzaspleef;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Manages the Pizza Spleef game state, players, and game flow.
 */
public class GameManager {

    private final PizzaSpleefPlugin plugin;
    private final Map<UUID, PlayerData> players;
    private final List<UUID> queue;

    private GameState gameState;
    private BukkitTask countdownTask;
    private BukkitTask gameTask;
    private BukkitTask goldenEggTask;
    private int countdownSeconds;
    private boolean goldenEggSpawned;
    private Location goldenEggLocation;

    public enum GameState {
        WAITING, COUNTDOWN, RUNNING, ENDING
    }

    public GameManager(PizzaSpleefPlugin plugin) {
        this.plugin = plugin;
        this.players = new HashMap<>();
        this.queue = new ArrayList<>();
        this.gameState = GameState.WAITING;
        this.goldenEggSpawned = false;
    }

    public boolean joinQueue(Player player) {
        if (queue.contains(player.getUniqueId())) {
            sendMessage(player, getMessage("already-in-queue"));
            return false;
        }
        if (gameState == GameState.RUNNING) {
            sendMessage(player, getMessage("game-in-progress"));
            return false;
        }
        int maxPlayers = plugin.getConfig().getInt("game.max-players", 16);
        if (queue.size() >= maxPlayers) {
            sendMessage(player, "&cThe game is full!");
            return false;
        }

        queue.add(player.getUniqueId());
        teleportToSpawn(player);
        player.setGameMode(GameMode.ADVENTURE);
        player.getInventory().clear();

        String message = getMessage("joined-queue")
                .replace("%current%", String.valueOf(queue.size()))
                .replace("%max%", String.valueOf(maxPlayers));
        sendMessage(player, message);
        broadcastToQueue(ChatColor.GREEN + player.getName() + " joined! " +
                ChatColor.GRAY + "(" + queue.size() + "/" + maxPlayers + ")");

        int minPlayers = plugin.getConfig().getInt("game.min-players", 2);
        if (queue.size() >= minPlayers && gameState == GameState.WAITING) {
            startCountdown();
        }
        return true;
    }

    public boolean leaveQueue(Player player) {
        UUID playerId = player.getUniqueId();
        if (!queue.contains(playerId) && !players.containsKey(playerId)) {
            sendMessage(player, getMessage("not-in-queue"));
            return false;
        }
        if (gameState == GameState.RUNNING && players.containsKey(playerId)) {
            eliminatePlayer(player, false);
        }
        queue.remove(playerId);
        players.remove(playerId);
        sendMessage(player, getMessage("left-queue"));
        player.getInventory().clear();
        player.setGameMode(GameMode.SURVIVAL);

        int minPlayers = plugin.getConfig().getInt("game.min-players", 2);
        if (queue.size() < minPlayers && gameState == GameState.COUNTDOWN) {
            cancelCountdown();
        }
        if (gameState == GameState.RUNNING) {
            checkForWinner();
        }
        return true;
    }

    public void startCountdown() {
        if (gameState != GameState.WAITING) return;
        gameState = GameState.COUNTDOWN;
        countdownSeconds = plugin.getConfig().getInt("game.countdown-seconds", 30);

        countdownTask = new BukkitRunnable() {
            @Override
            public void run() {
                if (countdownSeconds <= 0) {
                    startGame();
                    cancel();
                    return;
                }
                if (countdownSeconds <= 10 || countdownSeconds % 10 == 0) {
                    String message = getMessage("game-starting")
                            .replace("%seconds%", String.valueOf(countdownSeconds));
                    broadcastToQueue(message);
                    for (UUID playerId : queue) {
                        Player p = Bukkit.getPlayer(playerId);
                        if (p != null) p.playSound(p.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1.0f, 1.0f);
                    }
                }
                countdownSeconds--;
            }
        }.runTaskTimer(plugin, 0L, 20L);
    }

    private void cancelCountdown() {
        if (countdownTask != null) {
            countdownTask.cancel();
            countdownTask = null;
        }
        gameState = GameState.WAITING;
        int minPlayers = plugin.getConfig().getInt("game.min-players", 2);
        broadcastToQueue(getMessage("not-enough-players").replace("%min%", String.valueOf(minPlayers)));
    }

    public void startGame() {
        gameState = GameState.RUNNING;
        goldenEggSpawned = false;
        plugin.getArenaManager().generateArena();

        int lives = plugin.getConfig().getInt("game.lives", 3);
        for (UUID playerId : queue) {
            Player player = Bukkit.getPlayer(playerId);
            if (player != null) {
                players.put(playerId, new PlayerData(playerId, player.getName(), lives));
                player.getInventory().clear();
                player.getInventory().addItem(new ItemStack(Material.DIAMOND_PICKAXE));
                player.setGameMode(GameMode.SURVIVAL);
                teleportToArena(player);
            }
        }

        broadcastToPlayers(getMessage("game-started"));
        for (UUID playerId : players.keySet()) {
            Player p = Bukkit.getPlayer(playerId);
            if (p != null) p.playSound(p.getLocation(), Sound.ENTITY_ENDER_DRAGON_GROWL, 1.0f, 1.0f);
        }

        int goldenEggTime = plugin.getConfig().getInt("game.golden-egg-spawn-time", 60);
        goldenEggTask = new BukkitRunnable() {
            @Override
            public void run() { spawnGoldenEgg(); }
        }.runTaskLater(plugin, goldenEggTime * 20L);

        startGameTick();
    }

    private void startGameTick() {
        gameTask = new BukkitRunnable() {
            @Override
            public void run() {
                if (gameState != GameState.RUNNING) { cancel(); return; }
                int winTime = plugin.getConfig().getInt("game.golden-egg-win-time", 20);
                for (PlayerData data : players.values()) {
                    if (data.hasWonByGoldenEgg(winTime)) {
                        Player winner = Bukkit.getPlayer(data.getPlayerId());
                        if (winner != null) { endGame(winner); cancel(); return; }
                    }
                }
                checkForWinner();
            }
        }.runTaskTimer(plugin, 20L, 20L);
    }

    private void spawnGoldenEgg() {
        if (gameState != GameState.RUNNING || goldenEggSpawned) return;
        int centerX = plugin.getConfig().getInt("arena.center.x", 0);
        int centerY = plugin.getConfig().getInt("arena.center.y", 100);
        int centerZ = plugin.getConfig().getInt("arena.center.z", 0);
        World world = plugin.getGameWorld();
        if (world == null) return;

        goldenEggLocation = new Location(world, centerX, centerY + 1, centerZ);
        world.getBlockAt(goldenEggLocation).setType(Material.GOLD_BLOCK);
        goldenEggSpawned = true;
        broadcastToPlayers(getMessage("golden-egg-spawned"));
        for (UUID playerId : players.keySet()) {
            Player p = Bukkit.getPlayer(playerId);
            if (p != null) p.playSound(p.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.0f);
        }
    }

    public void handleGoldenEggMined(Player player) {
        PlayerData data = players.get(player.getUniqueId());
        if (data == null) return;
        data.setHasGoldenEgg(true);
        int winTime = plugin.getConfig().getInt("game.golden-egg-win-time", 20);
        broadcastToPlayers(getMessage("golden-egg-mined")
                .replace("%player%", player.getName())
                .replace("%seconds%", String.valueOf(winTime)));
    }

    public void handlePlayerDeath(Player player) {
        PlayerData data = players.get(player.getUniqueId());
        if (data == null || data.isEliminated()) return;
        data.loseLife();

        if (data.isEliminated()) {
            eliminatePlayer(player, true);
        } else {
            sendMessage(player, getMessage("player-died").replace("%lives%", String.valueOf(data.getLives())));
            broadcastToPlayers(getMessage("player-eliminated")
                    .replace("%player%", player.getName())
                    .replace("%lives%", String.valueOf(data.getLives())));
            teleportToArena(player);
            player.setHealth(20.0);
            player.setFoodLevel(20);
        }
    }

    private void eliminatePlayer(Player player, boolean broadcast) {
        PlayerData data = players.get(player.getUniqueId());
        if (data != null) data.setEliminated(true);
        player.setGameMode(GameMode.SPECTATOR);
        player.getInventory().clear();
        if (broadcast) {
            sendMessage(player, getMessage("player-out"));
            broadcastToPlayers(getMessage("player-eliminated")
                    .replace("%player%", player.getName()).replace("%lives%", "0"));
        }
        checkForWinner();
    }

    private void checkForWinner() {
        if (gameState != GameState.RUNNING) return;
        List<UUID> alivePlayers = new ArrayList<>();
        for (Map.Entry<UUID, PlayerData> entry : players.entrySet()) {
            if (!entry.getValue().isEliminated()) alivePlayers.add(entry.getKey());
        }
        if (alivePlayers.size() <= 1) {
            if (alivePlayers.size() == 1) {
                endGame(Bukkit.getPlayer(alivePlayers.get(0)));
            } else {
                endGame(null);
            }
        }
    }

    public void endGame(Player winner) {
        gameState = GameState.ENDING;
        if (gameTask != null) { gameTask.cancel(); gameTask = null; }
        if (goldenEggTask != null) { goldenEggTask.cancel(); goldenEggTask = null; }

        if (winner != null) {
            broadcastToPlayers(getMessage("winner").replace("%player%", winner.getName()));
            for (UUID playerId : players.keySet()) {
                Player p = Bukkit.getPlayer(playerId);
                if (p != null) p.playSound(p.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0f, 1.0f);
            }
        }
        new BukkitRunnable() {
            @Override
            public void run() { resetGame(); }
        }.runTaskLater(plugin, 100L);
    }

    public void stopGame(boolean silent) {
        if (gameState == GameState.WAITING) return;
        if (countdownTask != null) { countdownTask.cancel(); countdownTask = null; }
        if (gameTask != null) { gameTask.cancel(); gameTask = null; }
        if (goldenEggTask != null) { goldenEggTask.cancel(); goldenEggTask = null; }
        if (!silent) broadcastToPlayers(getMessage("game-stopped"));
        resetGame();
    }

    private void resetGame() {
        for (UUID playerId : players.keySet()) {
            Player player = Bukkit.getPlayer(playerId);
            if (player != null) {
                player.getInventory().clear();
                player.setGameMode(GameMode.SURVIVAL);
                player.removePotionEffect(PotionEffectType.BLINDNESS);
                player.removePotionEffect(PotionEffectType.SPEED);
                player.removePotionEffect(PotionEffectType.JUMP);
                player.removePotionEffect(PotionEffectType.INVISIBILITY);
                player.removePotionEffect(PotionEffectType.SLOW);
                teleportToSpawn(player);
            }
        }
        players.clear();
        queue.clear();
        goldenEggSpawned = false;
        goldenEggLocation = null;
        plugin.getArenaManager().resetArena();
        gameState = GameState.WAITING;
    }

    private void teleportToSpawn(Player player) {
        World world = plugin.getGameWorld();
        if (world == null) return;
        double x = plugin.getConfig().getDouble("spawn.x", 0);
        double y = plugin.getConfig().getDouble("spawn.y", 110);
        double z = plugin.getConfig().getDouble("spawn.z", 0);
        float yaw = (float) plugin.getConfig().getDouble("spawn.yaw", 0);
        float pitch = (float) plugin.getConfig().getDouble("spawn.pitch", 0);
        player.teleport(new Location(world, x, y, z, yaw, pitch));
    }

    private void teleportToArena(Player player) {
        World world = plugin.getGameWorld();
        if (world == null) return;
        int centerX = plugin.getConfig().getInt("arena.center.x", 0);
        int centerY = plugin.getConfig().getInt("arena.center.y", 100);
        int centerZ = plugin.getConfig().getInt("arena.center.z", 0);
        int radius = plugin.getConfig().getInt("arena.radius", 30);
        double angle = Math.random() * 2 * Math.PI;
        double distance = Math.random() * (radius - 5);
        int x = centerX + (int) (Math.cos(angle) * distance);
        int z = centerZ + (int) (Math.sin(angle) * distance);
        player.teleport(new Location(world, x + 0.5, centerY + 2, z + 0.5));
    }

    public void applyToppingEffect(Player player, ToppingEffect topping) {
        PlayerData data = players.get(player.getUniqueId());
        if (data != null) data.incrementToppingsCollected();

        int duration = plugin.getConfig().getInt("toppings." + topping.name().toLowerCase() + ".duration", 10) * 20;
        int amplifier = plugin.getConfig().getInt("toppings." + topping.name().toLowerCase() + ".amplifier", 0);

        switch (topping) {
            case OLIVE -> {
                for (UUID playerId : players.keySet()) {
                    if (!playerId.equals(player.getUniqueId())) {
                        Player other = Bukkit.getPlayer(playerId);
                        if (other != null && !players.get(playerId).isEliminated()) {
                            other.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, duration, 0));
                        }
                    }
                }
            }
            case PEPPERONI -> player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, duration, amplifier));
            case PEPPER -> player.addPotionEffect(new PotionEffect(PotionEffectType.JUMP, duration, amplifier));
            case ONION -> player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, duration, 0));
            case SAUSAGE -> {
                int amount = plugin.getConfig().getInt("toppings.sausage.amount", 3);
                player.getInventory().addItem(new ItemStack(Material.CREEPER_SPAWN_EGG, amount));
            }
            case MUSHROOM -> {
                int potionAmount = plugin.getConfig().getInt("toppings.mushroom.amount", 3);
                ItemStack potion = createSlownessPotion();
                potion.setAmount(potionAmount);
                player.getInventory().addItem(potion);
            }
        }
        sendMessage(player, getMessage("topping-effect").replace("%topping%", topping.getDisplayName()));
        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.5f, 1.5f);
    }

    private ItemStack createSlownessPotion() {
        ItemStack potion = new ItemStack(Material.SPLASH_POTION);
        org.bukkit.inventory.meta.PotionMeta meta = (org.bukkit.inventory.meta.PotionMeta) potion.getItemMeta();
        if (meta != null) {
            meta.addCustomEffect(new PotionEffect(PotionEffectType.SLOW, 200, 1), true);
            meta.setDisplayName(ChatColor.GRAY + "Slowness Potion");
            potion.setItemMeta(meta);
        }
        return potion;
    }

    private void broadcastToQueue(String message) {
        for (UUID playerId : queue) {
            Player p = Bukkit.getPlayer(playerId);
            if (p != null) sendMessage(p, message);
        }
    }

    private void broadcastToPlayers(String message) {
        for (UUID playerId : players.keySet()) {
            Player p = Bukkit.getPlayer(playerId);
            if (p != null) sendMessage(p, message);
        }
    }

    private void sendMessage(Player player, String message) {
        String prefix = getMessage("prefix");
        player.sendMessage(ChatColor.translateAlternateColorCodes('&', prefix + message));
    }

    private String getMessage(String key) {
        return plugin.getConfig().getString("messages." + key, key);
    }

    public boolean isGameRunning() { return gameState == GameState.RUNNING; }
    public GameState getGameState() { return gameState; }
    public boolean isPlayerInGame(UUID playerId) { return players.containsKey(playerId) || queue.contains(playerId); }
    public PlayerData getPlayerData(UUID playerId) { return players.get(playerId); }
    public int getQueueSize() { return queue.size(); }
    public int getAlivePlayerCount() {
        int count = 0;
        for (PlayerData data : players.values()) if (!data.isEliminated()) count++;
        return count;
    }
    public boolean isGoldenEggSpawned() { return goldenEggSpawned; }
    public Location getGoldenEggLocation() { return goldenEggLocation; }
}
