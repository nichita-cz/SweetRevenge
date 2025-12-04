package game.characters;

public class Trainer extends NPC {


    private int trainingBoost;

    public Trainer(String name, String role, String dialogue, int trainingBoost, String imagePath) {
        super(name, role, dialogue, imagePath);
        this.trainingBoost = trainingBoost;
    }

    @Override
    public void interact() {
        System.out.println(getDialogue());
        System.out.println("You feel stronger! +" + trainingBoost + " strength");
    }

    public int getBoost() {
        return trainingBoost;
    }
}