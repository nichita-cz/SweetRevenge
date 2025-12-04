package game.objects;

public class Food extends GameObject{

    
    
    
    private int healthRestore;
    private int powerBoost;

    public Food(String name, int healthRestore, int powerBoost) {
        super(name);
        this.healthRestore = healthRestore;
        this.powerBoost = powerBoost;
    }


    public int getHealthRestore() {
        return healthRestore;
    }

    public int getPowerBoost() {
        return powerBoost;
    }
    
    @Override
    public String toString() {
        return String.format("%s [Food] - Health: +%d, Power: +%d", 
            name, healthRestore, powerBoost);
    }
    
}
