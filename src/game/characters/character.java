package game.characters;

import java.io.Serializable;

// Abstract base class for all characters in the game (player and enemies).
// Implements Serializable to allow saving/loading character data to files.
public abstract class character implements Serializable {
    // Version ID for serialization - keeps save files compatible across game updates
    private static final long serialVersionUID = 1L;

    // Character properties - protected so child classes can access them
    protected String name;   // Character's name
    protected int health;    // Current health points

    // Constructor to create a new character
    public character(String name, int health) {
        this.name = name;
        this.health = health;
    }

    // Get the character's name
    public String getName() {
        return name;
    }

    // Get the character's current health
    public int getHealth() {
        return health;
    }
    
    // Set the character's health directly
    public void setHealth(int health) {
        this.health = health;
    }

    // Calculate attack damage - must be implemented by child classes
    public abstract int attackPower();

    // Apply damage to this character
    public void takeDamage(int damage) {
        this.health -= damage;
        // Prevent health from going below 0
        if (this.health < 0) {
            this.health = 0;
        }
    }

    // Check if character is still alive
    public boolean isAlive() {
        return this.health > 0;
    }

    // Restore health points
    public void heal(int amount) {
        int newHealth = this.health + amount;
        // Cap health at 100 (max health)
        this.health = Math.min(newHealth, 100);
        System.out.println("You healed! Health is now " + this.health);
    }
 
    
}
