package game.utils;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

import game.characters.mainCHaracter;

// Utility class for managing game save files.
// Handles saving, loading, and deleting character data.
// Supports up to 6 save slots.
public class SaveManager {
    
    private static final String SAVE_DIR = "saves/";  // Directory where saves are stored
    private static final int MAX_SAVES = 6;           // Maximum number of save slots
    
    // Static initializer - runs when class is first loaded
    // Creates the saves directory if it doesn't exist
    static {
        File dir = new File(SAVE_DIR);
        if (!dir.exists()) {
            dir.mkdirs();  // Create directory and any parent directories
        }
    }
    
    // Save game state to a specific slot (1-6)
    // Returns true if save was successful, false otherwise
    public static boolean saveGame(GameState gameState, int slot) {
        // Validate slot number
        if (slot < 1 || slot > MAX_SAVES) {
            System.err.println("Invalid slot number: " + slot);
            return false;
        }
        
        // Create file path for this slot (e.g., "saves/save1.dat")
        String filePath = SAVE_DIR + "save" + slot + ".dat";
        String tempFilePath = SAVE_DIR + "save" + slot + ".tmp";
        
        // Try-with-resources automatically closes the stream
        try {
            // First write to a temporary file
            try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(tempFilePath))) {
                out.writeObject(gameState);  // Serialize game state to file
                out.flush();
            }
            
            // If temp file was written successfully, replace the old save
            File tempFile = new File(tempFilePath);
            File saveFile = new File(filePath);
            
            // Delete old save if it exists
            if (saveFile.exists()) {
                saveFile.delete();
            }
            
            // Rename temp file to actual save file
            if (tempFile.renameTo(saveFile)) {
                System.out.println("Game saved to slot " + slot);
                return true;
            } else {
                System.err.println("Failed to rename temp file to save file");
                return false;
            }
        } catch (IOException e) {
            System.err.println("Error saving game: " + e.getMessage());
            e.printStackTrace();
            // Clean up temp file if it exists
            new File(tempFilePath).delete();
            return false;
        }
    }
    
    // Save a character to a specific slot (1-6) - Legacy method
    // Returns true if save was successful, false otherwise
    public static boolean saveCharacter(mainCHaracter character, int slot) {
        GameState gameState = new GameState(character, "Map", 0);
        return saveGame(gameState, slot);
    }
    
    // Load game state from a specific slot (1-6)
    // Returns the loaded GameState object, or null if load failed
    public static GameState loadGame(int slot) {
        // Validate slot number
        if (slot < 1 || slot > MAX_SAVES) {
            System.err.println("Invalid slot number: " + slot);
            return null;
        }
        
        String filePath = SAVE_DIR + "save" + slot + ".dat";
        File file = new File(filePath);
        
        // Check if save file exists
        if (!file.exists()) {
            System.out.println("No save found in slot " + slot);
            return null;
        }
        
        // Try-with-resources automatically closes the stream
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(filePath))) {
            Object obj = in.readObject();
            
            // Handle both old saves (mainCHaracter) and new saves (GameState)
            if (obj instanceof GameState) {
                GameState gameState = (GameState) obj;
                System.out.println("Game loaded from slot " + slot);
                return gameState;
            } else if (obj instanceof mainCHaracter) {
                // Legacy save - convert to GameState
                mainCHaracter character = (mainCHaracter) obj;
                GameState gameState = new GameState(character, "Map", 0);
                System.out.println("Legacy character loaded from slot " + slot);
                return gameState;
            }
            return null;
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error loading game: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
    
    // Load a character from a specific slot (1-6) - Legacy method
    // Returns the loaded mainCHaracter object, or null if load failed
    public static mainCHaracter loadCharacter(int slot) {
        GameState gameState = loadGame(slot);
        return gameState != null ? gameState.getCharacter() : null;
    }
    
    // Find the next available (empty) save slot
    // Returns slot number (1-6), or -1 if all slots are full
    public static int getNextAvailableSlot() {
        for (int i = 1; i <= MAX_SAVES; i++) {
            String filePath = SAVE_DIR + "save" + i + ".dat";
            if (!new File(filePath).exists()) {
                return i;  // Found an empty slot
            }
        }
        return -1; // All slots full
    }
    
    // Check if a specific slot has a save file
    // Returns true if save exists, false otherwise
    public static boolean slotHasSave(int slot) {
        if (slot < 1 || slot > MAX_SAVES) {
            return false;
        }
        String filePath = SAVE_DIR + "save" + slot + ".dat";
        return new File(filePath).exists();
    }
    
    // Delete a save file from a specific slot (1-6)
    // Returns true if delete was successful, false otherwise
    public static boolean deleteSave(int slot) {
        if (slot < 1 || slot > MAX_SAVES) {
            return false;
        }
        String filePath = SAVE_DIR + "save" + slot + ".dat";
        File file = new File(filePath);
        if (file.exists()) {
            return file.delete();  // Delete the file
        }
        return false;  // File doesn't exist
    }
    
    // Get information about all save slots
    // Useful for displaying save list or debugging
    // Returns array of 6 strings with save slot information
    public static String[] getAllSavesInfo() {
        String[] info = new String[MAX_SAVES];
        
        for (int i = 0; i < MAX_SAVES; i++) {
            int slot = i + 1;
            if (slotHasSave(slot)) {
                // Slot has a save - load and display game info
                GameState gameState = loadGame(slot);
                if (gameState != null && gameState.getCharacter() != null) {
                    mainCHaracter character = gameState.getCharacter();
                    info[i] = "Save " + slot + ": " + character.getName() + " @ " + gameState.getCurrentLocation();
                } else {
                    info[i] = "Save " + slot + ": [Corrupted]";
                }
            } else {
                // Slot is empty
                info[i] = "Save " + slot + ": [Empty]";
            }
        }
        return info;
    }
}
