package game.characters;

import java.io.Serializable;

public abstract class NPC implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String name;
    private String role;
    private String dialogue;
    private String imagePath;

    public NPC(String name, String role, String dialogue) {
        this.name = name;
        this.role = role;
        this.dialogue = dialogue;
    }
    
    public NPC(String name, String role, String dialogue, String imagePath) {
        this.name = name;
        this.role = role;
        this.dialogue = dialogue;
        this.imagePath = imagePath;
    }

    public String getName(){
        return name;
    }

    public String getRole(){
        return role;
    }

    public String getDialogue(){
        return dialogue;
    }
    
    public String getImagePath(){
        return imagePath;
    }
    
    public void setImagePath(String imagePath){
        this.imagePath = imagePath;
    }

    public abstract void interact();

}
