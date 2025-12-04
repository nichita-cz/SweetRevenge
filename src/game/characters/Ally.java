package game.characters;

public class Ally extends NPC {

    private int supportBonus; // Bonus they provide (strength, health, etc.)
    private String supportType; // "strength", "health", "money"

    public Ally(String name, String dialogue, String supportType, int supportBonus, String imagePath) {
        super(name, "Ally", dialogue, imagePath);
        this.supportType = supportType;
        this.supportBonus = supportBonus;
    }

    @Override
    public void interact() {
        System.out.println(getName() + ": " + getDialogue());
        System.out.println("*" + getName() + " provides " + supportType + " support: +" + supportBonus + "*");
    }

    public int getSupportBonus() {
        return supportBonus;
    }

    public String getSupportType() {
        return supportType;
    }
}
