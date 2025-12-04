package game.characters;

import java.io.Serializable;

public class Questgiver extends NPC implements Serializable {
    private static final long serialVersionUID = 2L;

    private String questName;
    private String questDescription;
    private int reward;
    private boolean questCompleted;

    public Questgiver(String name, String dialogue, String questName, String questDescription, int reward, String imagePath) {
        super(name, "Quest Giver", dialogue, imagePath);
        this.questName = questName;
        this.questDescription = questDescription;
        this.reward = reward;
        this.questCompleted = false;
    }

    @Override
    public void interact() {
        if (!questCompleted) {
            System.out.println(getName() + ": " + getDialogue());
            System.out.println("Quest: " + questName);
            System.out.println(questDescription);
            System.out.println("Reward: $" + reward);
        } else {
            System.out.println(getName() + ": Thank you for completing the quest!");
        }
    }

    public String getQuestName() {
        return questName;
    }

    public String getQuestDescription() {
        return questDescription;
    }

    public int getReward() {
        return reward;
    }

    public boolean isQuestCompleted() {
        return questCompleted;
    }

    public void completeQuest() {
        this.questCompleted = true;
    }
}
