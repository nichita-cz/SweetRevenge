package game.utils;

import java.io.Serializable;

import game.characters.mainCHaracter;

public class GameState implements Serializable {

    private static final long serialVersionUID = 1L;
    
    private mainCHaracter character;
    private String currentLocation;
    private int money;
    private QuestManager questManager;
    
    public GameState(mainCHaracter character, String currentLocation, int money) {
        this.character = character;
        this.currentLocation = currentLocation;
        this.money = money;
        this.questManager = new QuestManager();
    }
    
    // Getters
    public mainCHaracter getCharacter() {
        return character;
    }
    
    public String getCurrentLocation() {
        return currentLocation;
    }
    
    public int getMoney() {
        return money;
    }
    
    // Setters
    public void setCharacter(mainCHaracter character) {
        this.character = character;
    }
    
    public void setCurrentLocation(String currentLocation) {
        this.currentLocation = currentLocation;
    }
    
    public void setMoney(int money) {
        this.money = money;
    }
    
    public QuestManager getQuestManager() {
        return questManager;
    }
    
    public void setQuestManager(QuestManager questManager) {
        this.questManager = questManager;
    }
}
