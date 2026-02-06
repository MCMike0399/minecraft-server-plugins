package com.example.skyblock;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.*;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the ChallengeManager - challenge loading, completion, and rewards.
 */
public class ChallengeManagerTest {

    private ServerMock server;
    private SkyblockPlugin plugin;
    private ChallengeManager challengeManager;

    @BeforeEach
    public void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(SkyblockPlugin.class);
        challengeManager = plugin.getChallengeManager();
    }

    @AfterEach
    public void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    @DisplayName("Challenges should be loaded from config")
    void testChallengesLoaded() {
        Map<String, ChallengeManager.Challenge> challenges = challengeManager.getChallenges();
        assertFalse(challenges.isEmpty(), "Challenges should be loaded from config");
    }

    @Test
    @DisplayName("collect-wood challenge should exist")
    void testCollectWoodChallengeExists() {
        Map<String, ChallengeManager.Challenge> challenges = challengeManager.getChallenges();
        assertTrue(challenges.containsKey("collect-wood"),
                "collect-wood challenge should exist");
    }

    @Test
    @DisplayName("collect-wood challenge should have correct properties")
    void testCollectWoodChallengeProperties() {
        ChallengeManager.Challenge challenge = challengeManager.getChallenges().get("collect-wood");
        assertNotNull(challenge);
        assertEquals("collect-wood", challenge.getId());
        assertEquals(Material.OAK_LOG, challenge.getMaterial());
        assertEquals(64, challenge.getAmount());
        assertEquals(100, challenge.getReward());
        assertNotNull(challenge.getDescription());
    }

    @Test
    @DisplayName("collect-cobble challenge should have correct properties")
    void testCollectCobbleChallengeProperties() {
        ChallengeManager.Challenge challenge = challengeManager.getChallenges().get("collect-cobble");
        assertNotNull(challenge);
        assertEquals(Material.COBBLESTONE, challenge.getMaterial());
        assertEquals(128, challenge.getAmount());
        assertEquals(150, challenge.getReward());
    }

    @Test
    @DisplayName("collect-diamond challenge should have correct properties")
    void testCollectDiamondChallengeProperties() {
        ChallengeManager.Challenge challenge = challengeManager.getChallenges().get("collect-diamond");
        assertNotNull(challenge);
        assertEquals(Material.DIAMOND, challenge.getMaterial());
        assertEquals(8, challenge.getAmount());
        assertEquals(500, challenge.getReward());
    }

    @Test
    @DisplayName("Challenge should not be completed by default")
    void testChallengeNotCompletedByDefault() {
        PlayerMock player = server.addPlayer();
        assertFalse(challengeManager.isChallengeCompleted(player.getUniqueId(), "collect-wood"));
    }

    @Test
    @DisplayName("Challenge should fail without required items")
    void testChallengeFailsWithoutItems() {
        PlayerMock player = server.addPlayer();
        while (player.nextMessage() != null) {}

        boolean result = challengeManager.attemptChallenge(player, "collect-wood");
        assertFalse(result, "Challenge should fail without items");
        assertFalse(challengeManager.isChallengeCompleted(player.getUniqueId(), "collect-wood"));
    }

    @Test
    @DisplayName("Challenge should succeed with sufficient items")
    void testChallengeSucceedsWithItems() {
        PlayerMock player = server.addPlayer();
        while (player.nextMessage() != null) {}

        // Give the player 64 oak logs
        player.getInventory().addItem(new ItemStack(Material.OAK_LOG, 64));

        boolean result = challengeManager.attemptChallenge(player, "collect-wood");
        assertTrue(result, "Challenge should succeed with items");
        assertTrue(challengeManager.isChallengeCompleted(player.getUniqueId(), "collect-wood"));
    }

    @Test
    @DisplayName("Challenge items should be consumed on completion")
    void testItemsConsumedOnCompletion() {
        PlayerMock player = server.addPlayer();
        player.getInventory().clear();
        player.getInventory().addItem(new ItemStack(Material.OAK_LOG, 64));

        challengeManager.attemptChallenge(player, "collect-wood");

        // Items should be removed
        assertFalse(player.getInventory().containsAtLeast(new ItemStack(Material.OAK_LOG), 64),
                "Items should be consumed after challenge completion");
    }

    @Test
    @DisplayName("Completed challenge should not be completable again")
    void testChallengeNotReCompletable() {
        PlayerMock player = server.addPlayer();
        while (player.nextMessage() != null) {}

        // Complete the challenge
        player.getInventory().addItem(new ItemStack(Material.OAK_LOG, 64));
        assertTrue(challengeManager.attemptChallenge(player, "collect-wood"));
        while (player.nextMessage() != null) {}

        // Try again with more items
        player.getInventory().addItem(new ItemStack(Material.OAK_LOG, 64));
        assertFalse(challengeManager.attemptChallenge(player, "collect-wood"),
                "Should not be able to complete the same challenge twice");
    }

    @Test
    @DisplayName("Unknown challenge should fail")
    void testUnknownChallengeFails() {
        PlayerMock player = server.addPlayer();
        while (player.nextMessage() != null) {}

        boolean result = challengeManager.attemptChallenge(player, "nonexistent-challenge");
        assertFalse(result, "Unknown challenge should fail");
    }

    @Test
    @DisplayName("Challenges map should be unmodifiable")
    void testChallengesMapUnmodifiable() {
        Map<String, ChallengeManager.Challenge> challenges = challengeManager.getChallenges();
        assertThrows(UnsupportedOperationException.class,
                () -> challenges.put("test", null),
                "Challenges map should be unmodifiable");
    }

    @Test
    @DisplayName("All configured challenges should have valid materials")
    void testAllChallengesHaveValidMaterials() {
        for (ChallengeManager.Challenge challenge : challengeManager.getChallenges().values()) {
            assertNotNull(challenge.getMaterial(),
                    "Challenge " + challenge.getId() + " should have a valid material");
            assertTrue(challenge.getAmount() > 0,
                    "Challenge " + challenge.getId() + " should have a positive amount");
            assertTrue(challenge.getReward() >= 0,
                    "Challenge " + challenge.getId() + " should have a non-negative reward");
        }
    }
}
