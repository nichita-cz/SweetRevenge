package game.objects;

public class Weapon extends GameObject{
    private int damage;
    private double criticalChance;

    public Weapon(String name,int damage, double criticalChance) {
        super(name);
        this.damage = damage;
        this.criticalChance = criticalChance;
    }

    public int getDamage() {
        return damage;
    }

    public double getCriticalChance() {
        return criticalChance;
    }
    
    @Override
    public String toString() {
        return String.format("%s [Weapon] - Damage: %d, Crit: %.0f%%", 
            name, damage, criticalChance * 100);
    }
    
}
