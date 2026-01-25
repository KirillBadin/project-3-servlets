package model;

import java.util.HashSet;
import java.util.Set;

public class PlayerState {
    private String currentStepId;
    private Set<String> inventory = new HashSet<>();
    private boolean gameOver = false;

    public PlayerState() {
        this.currentStepId = "start";
    }

    public String getCurrentStepId() { return currentStepId; }
    public void setCurrentStepId(String currentStepId) { this.currentStepId = currentStepId; }

    public Set<String> getInventory() { return new HashSet<>(inventory);  }
    public void addToInventory(String item) { inventory.add(item); }
    public boolean hasItem(String item) { return inventory.contains(item); }
    public void removeFromInventory(String item) { inventory.remove(item); }

    public boolean isGameOver() { return gameOver; }
    public void setGameOver(boolean gameOver) { this.gameOver = gameOver; }
}