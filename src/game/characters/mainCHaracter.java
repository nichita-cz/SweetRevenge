package game.characters;

import java.util.List;

import game.objects.GameObject;
import game.objects.Weapon;
import game.utils.Container;

public class mainCHaracter extends character {
    // Version ID for serialization - different from parent class
    private static final long serialVersionUID = 2L;

    private int strength;    
    private String power;
    private String avatarPath;  // Path to character avatar image
    private Container<GameObject> inventory;
    private Weapon equippedWeapon;
    
    
    public mainCHaracter(String name, int health, int strength, String power) {
        super(name, health); 
        this.strength = strength;
        this.power = power;
        this.avatarPath = getDefaultAvatarPath(power);
        this.inventory = new Container<>(50); // Max 50 items
    }
    
    // Get default avatar path based on class
    private String getDefaultAvatarPath(String characterClass) {
        if (characterClass == null) return "/images/default.png";
        
        switch (characterClass.toLowerCase()) {
            case "boxer":
                return "/images/boxer.png";
            case "assassin":
                return "/images/assassin.png";
            case "street fighter":
                return "/images/streetfighter.png";
            case "warrior":
                return "/images/warrior.png";
            case "brawler":
                return "/images/brawler.png";
            default:
                return "/images/default.png";
        }
    }

    @Override
    public int attackPower() {
        int baseDamage = 15;  

        // Critical hit mechanics
        double criticalHitChance = 0.2;         
        double criticalHitMultiplier = 2.0;     
        
        // Damage bonus based on strength stat
        if (strength < 20) {
            baseDamage += 5;   
        } else if (strength >= 20 && strength < 50) {
            baseDamage += 10; 
        } else {
            baseDamage += 20;  
        }

        // Check for critical hit
        if (Math.random() < criticalHitChance) {
            System.out.println("Critical Hit!");
            return (int)(baseDamage * criticalHitMultiplier);
        }
        
        return baseDamage;        
    }

    public void setStrength(int strength) {
        this.strength = strength;
    }

	public int getStrength() {
		return strength;
	}

    public List<GameObject> getInventory() {
        return inventory.getItems();
    }

    public void addToInventory(GameObject item) {
        inventory.add(item);
    }

    public void removeItem(GameObject item) {
        inventory.remove(item);
    }
    
    public boolean isInventoryFull() {
        return inventory.isFull();
    }
    
    public int getInventorySize() {
        return inventory.size();
    }
    
    public int getMaxInventorySize() {
        return inventory.getMaxCapacity();
    }

    public void setEquippedWeapon(Weapon weapon) {
        this.equippedWeapon = weapon;
    }
    public Weapon getEquippedWeapon() {
        return equippedWeapon;
    }
    
    public String getPower() {
        return power;
    }
    
    public void setPower(String power) {
        this.power = power;
    }
    
    public String getAvatarPath() {
        return avatarPath;
    }
    
    public void setAvatarPath(String avatarPath) {
        this.avatarPath = avatarPath;
    }
}
