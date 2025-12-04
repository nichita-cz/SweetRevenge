package game.characters;

// Enemy character class.
// Represents hostile NPCs that the player fights against.
public class Enemy extends character {
    // Version ID for serialization
    private static final long serialVersionUID = 3L;

    private int damage;  // Fixed damage amount this enemy deals

    // Create a new enemy
    public Enemy(String name, int health, int damage) {
        super(name, health);  // Call parent constructor
        this.damage = damage;
    }

    // Calculate enemy's attack damage
    // Enemies deal fixed damage (no critical hits or bonuses)
    @Override
    public int attackPower() {
        return this.damage;
    }

    public int getDamage() {
        return damage;
    }

    public int getMaxHealth() {
        return super.getHealth();
    }
    
}
