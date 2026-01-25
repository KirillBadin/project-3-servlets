package model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class PlayerStateTest {
    private PlayerState playerState;

    @BeforeEach
    void setUp() {
        playerState = new PlayerState();
    }

    @Test
    void testDefaultConstructor() {
        assertEquals("start", playerState.getCurrentStepId());
        assertNotNull(playerState.getInventory());
        assertTrue(playerState.getInventory().isEmpty());
        assertFalse(playerState.isGameOver());
    }

    @Test
    void testSetAndGetCurrentStepId() {
        playerState.setCurrentStepId("test_step");
        assertEquals("test_step", playerState.getCurrentStepId());
    }

    @Test
    void testAddToInventory() {
        playerState.addToInventory("key");
        assertTrue(playerState.hasItem("key"));
        assertEquals(1, playerState.getInventory().size());
    }

    @Test
    void testAddDuplicateItem() {
        playerState.addToInventory("key");
        playerState.addToInventory("key");
        assertTrue(playerState.hasItem("key"));
        assertEquals(1, playerState.getInventory().size());
    }

    @Test
    void testHasItem() {
        assertFalse(playerState.hasItem("key"));
        playerState.addToInventory("key");
        assertTrue(playerState.hasItem("key"));
        assertFalse(playerState.hasItem("nonexistent"));
    }

    @Test
    void testRemoveFromInventory() {
        playerState.addToInventory("key");
        playerState.addToInventory("lamp");

        playerState.removeFromInventory("key");

        assertFalse(playerState.hasItem("key"));
        assertTrue(playerState.hasItem("lamp"));
        assertEquals(1, playerState.getInventory().size());
    }

    @Test
    void testRemoveNonexistentItem() {
        playerState.removeFromInventory("nonexistent");
        assertEquals(0, playerState.getInventory().size());
    }

    @Test
    void testSetAndIsGameOver() {
        playerState.setGameOver(true);
        assertTrue(playerState.isGameOver());

        playerState.setGameOver(false);
        assertFalse(playerState.isGameOver());
    }

    @Test
    void testGetInventoryReturnsCopy() {
        playerState.addToInventory("key");
        Set<String> inventory = playerState.getInventory();

        // Modify the returned set
        inventory.add("lamp");

        // Original should not be affected
        assertFalse(playerState.hasItem("lamp"));
        assertEquals(1, playerState.getInventory().size());
    }

    @Test
    void testMultipleItems() {
        String[] items = {"key", "lamp", "map", "potion"};

        for (String item : items) {
            playerState.addToInventory(item);
        }

        assertEquals(items.length, playerState.getInventory().size());
        for (String item : items) {
            assertTrue(playerState.hasItem(item));
        }
    }
}