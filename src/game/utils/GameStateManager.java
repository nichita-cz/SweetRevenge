package game.utils;

import game.characters.mainCHaracter;

// Singleton class to manage the current game state during gameplay
public class GameStateManager {
    
    private static GameStateManager instance;
    private GameState currentGameState;
    private int currentSaveSlot = -1;
    
    private GameStateManager() {
        // Private constructor for singleton
    }
    
    public static GameStateManager getInstance() {
        if (instance == null) {
            instance = new GameStateManager();
        }
        return instance;
    }
    
    public void setGameState(GameState gameState) {
        this.currentGameState = gameState;
    }
    
    public GameState getGameState() {
        return currentGameState;
    }
    
    public void setCurrentLocation(String location) {
        if (currentGameState != null) {
            currentGameState.setCurrentLocation(location);
        }
    }
    
    public String getCurrentLocation() {
        return currentGameState != null ? currentGameState.getCurrentLocation() : "Map";
    }
    
    public mainCHaracter getCharacter() {
        return currentGameState != null ? currentGameState.getCharacter() : null;
    }
    
    public void setCurrentSaveSlot(int slot) {
        this.currentSaveSlot = slot;
    }
    
    public int getCurrentSaveSlot() {
        return currentSaveSlot;
    }
    
    // Auto-save the current game state
    public boolean autoSave() {
        if (currentGameState != null && currentSaveSlot > 0) {
            return SaveManager.saveGame(currentGameState, currentSaveSlot);
        }
        return false;
    }
    
    // Load a game and set it as current
    public boolean loadGameState(int slot) {
        GameState loadedState = SaveManager.loadGame(slot);
        if (loadedState != null) {
            this.currentGameState = loadedState;
            this.currentSaveSlot = slot;
            return true;
        }
        return false;
    }
    
    // Create a new game state
    public void newGame(mainCHaracter character) {
        this.currentGameState = new GameState(character, "Map", 500);
    }
}
