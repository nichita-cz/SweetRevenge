package game.characters;

public class StreetThug extends NPC {

    private int threatLevel; // How dangerous they are (0-10)
    private boolean hostile;

    public StreetThug(String name, String dialogue, int threatLevel, boolean hostile, String imagePath) {
        super(name, "Street Thug", dialogue, imagePath);
        this.threatLevel = threatLevel;
        this.hostile = hostile;
    }

    @Override
    public void interact() {
        System.out.println(getName() + ": " + getDialogue());
        if (hostile) {
            System.out.println("*" + getName() + " looks ready to fight!*");
        }
    }

    public int getThreatLevel() {
        return threatLevel;
    }

    public boolean isHostile() {
        return hostile;
    }

    public void setHostile(boolean hostile) {
        this.hostile = hostile;
    }
}
