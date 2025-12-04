package game.characters;

public class Informant extends NPC {

    private String information; // Secret information they provide

    public Informant(String name, String dialogue, String information, String imagePath) {
        super(name, "Informant", dialogue, imagePath);
        this.information = information;
    }

    @Override
    public void interact() {
        System.out.println(getName() + ": " + getDialogue());
        System.out.println("*whispers* " + information);
    }

    public String getInformation() {
        return information;
    }
}
