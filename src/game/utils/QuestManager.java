package game.utils;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import game.characters.Questgiver;

public class QuestManager implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final String QUEST_MOM_TRAINING = "Prove Your Strength";
    public static final String QUEST_TRAIN_AT_GYM = "Hit the Gym";
    public static final String QUEST_BUY_WEAPON = "Upgrade Your Arsenal";
    public static final String QUEST_BUY_FOOD = "Stock Up on Supplies";
    public static final String QUEST_THUG_KEY = "The Dark Alley Key";
    public static final String QUEST_GUARD_DEFEATED = "Path to the Boss";

    private List<Questgiver> availableQuests;
    private List<Questgiver> activeQuests;
    private List<Questgiver> completedQuests;

    public QuestManager() {
        this.availableQuests = new ArrayList<>();
        this.activeQuests = new ArrayList<>();
        this.completedQuests = new ArrayList<>();
        seedStarterQuests();
    }

    // Add a quest to available quests
    public void addAvailableQuest(Questgiver questgiver) {
        if (!availableQuests.contains(questgiver)) {
            availableQuests.add(questgiver);
        }
    }

    // Accept a quest (move from available to active)
    public void acceptQuest(Questgiver questgiver) {
        if (availableQuests.contains(questgiver)) {
            availableQuests.remove(questgiver);
            activeQuests.add(questgiver);
            System.out.println("Quest accepted: " + questgiver.getQuestName());
        }
    }

    // Complete a quest and give reward
    public void completeQuest(Questgiver questgiver) {
        if (activeQuests.contains(questgiver)) {
            activeQuests.remove(questgiver);
            completedQuests.add(questgiver);
            questgiver.completeQuest();

            // Give reward
            GameState state = GameStateManager.getInstance().getGameState();
            state.setMoney(state.getMoney() + questgiver.getReward());

            System.out.println("Quest completed: " + questgiver.getQuestName());
            System.out.println("Reward received: $" + questgiver.getReward());

            // Save and update HUD
            GameStateManager.getInstance().autoSave();
        }
    }

    public void completeQuestByName(String questName) {
        Questgiver quest = getActiveQuest(questName);
        if (quest == null) {
            quest = availableQuests.stream()
                    .filter(q -> q.getQuestName().equals(questName))
                    .findFirst()
                    .orElse(null);
            if (quest != null) {
                acceptQuest(quest);
            }
        }
        if (quest != null) {
            completeQuest(quest);
        }
    }

    // Check if a quest is active
    public boolean isQuestActive(String questName) {
        return activeQuests.stream()
                .anyMatch(q -> q.getQuestName().equals(questName));
    }

    // Check if a quest is completed
    public boolean isQuestCompleted(String questName) {
        return completedQuests.stream()
                .anyMatch(q -> q.getQuestName().equals(questName));
    }

    // Get active quest by name
    public Questgiver getActiveQuest(String questName) {
        return activeQuests.stream()
                .filter(q -> q.getQuestName().equals(questName))
                .findFirst()
                .orElse(null);
    }

    public List<Questgiver> getAvailableQuests() {
        return new ArrayList<>(availableQuests);
    }

    public List<Questgiver> getActiveQuests() {
        return new ArrayList<>(activeQuests);
    }

    public List<Questgiver> getCompletedQuests() {
        return new ArrayList<>(completedQuests);
    }

    // Get total active quest count
    public int getActiveQuestCount() {
        return activeQuests.size();
    }

    private void seedStarterQuests() {
        if (!availableQuests.isEmpty() || !activeQuests.isEmpty() || !completedQuests.isEmpty()) {
            return;
        }

        availableQuests.add(new Questgiver(
                "Mom",
                "Go train at the gym if you want to save the city! You need to be strong enough to face the dangers out there.",
                QUEST_MOM_TRAINING,
                "Train at the gym to show you're ready to save the city.",
                0,
                null));

        availableQuests.add(new Questgiver(
                "Coach Bruno",
                "No one takes down the Mafia without a serious pump.",
                QUEST_TRAIN_AT_GYM,
                "Head to the Gym and complete a training session to boost your strength.",
                150,
                null));

        availableQuests.add(new Questgiver(
                "Mira the Fixer",
                "Your fists are good, but steel is better.",
                QUEST_BUY_WEAPON,
                "Visit the Weapon Shop downtown and buy any new weapon.",
                200,
                null));

        availableQuests.add(new Questgiver(
                "Grandma Rosa",
                "You can't fight on an empty stomach, bambino.",
                QUEST_BUY_FOOD,
                "Stop by the Food Shop and buy something to recover between fights.",
                100,
                null));

        availableQuests.add(new Questgiver(
                "Whisper",
                "There's a dangerous thug lurking in the dark alley.",
                QUEST_THUG_KEY,
                "Defeat the thug in the dark alley to get the Boss House key.",
                0,
                null));

        availableQuests.add(new Questgiver(
                "Boss House Guard",
                "You'll have to get through me to reach the Mafia Boss!",
                QUEST_GUARD_DEFEATED,
                "Defeat the guard at the Boss House to unlock the Mafia House.",
                0,
                null));
    }
}
