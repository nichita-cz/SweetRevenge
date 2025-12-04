package game.objects;

import java.io.Serializable;

public class GameObject implements Serializable {

    private static final long serialVersionUID = 1L;

    protected String name;
    protected String iconPath; // Path to item icon image

            
    public GameObject(String name) {
        this.name = name;
        this.iconPath = "/images/items/default.png"; // Default icon
    }
    
    public GameObject(String name, String iconPath) {
        this.name = name;
        this.iconPath = iconPath;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
    
    public String getIconPath() {
        return iconPath;
    }
    
    public void setIconPath(String iconPath) {
        this.iconPath = iconPath;
    }
    
}
