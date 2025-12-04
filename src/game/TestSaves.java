package game;

import game.utils.SaveManager;

// Test utility to display all saved characters.
// Run this to see what's currently saved in all 6 slots.
// Usage: java -cp target/classes game.TestSaves
public class TestSaves {
    
    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("       SAVED CHARACTERS");
        System.out.println("========================================\n");
        
        // Get information about all 6 save slots
        String[] savesInfo = SaveManager.getAllSavesInfo();
        
        // Print each slot's information
        for (int i = 0; i < savesInfo.length; i++) {
            System.out.println(savesInfo[i]);
        }
        
        System.out.println("\n========================================");
        
        // Show which slot will be used for next character creation
        int nextSlot = SaveManager.getNextAvailableSlot();
        if (nextSlot == -1) {
            System.out.println("⚠️  All save slots are FULL!");
        } else {
            System.out.println("✅ Next available slot: " + nextSlot);
        }
        
        System.out.println("========================================");
    }
}
