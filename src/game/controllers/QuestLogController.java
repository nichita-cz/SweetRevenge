package game.controllers;

import game.characters.Questgiver;
import game.utils.QuestManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TabPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class QuestLogController {

    @FXML private TabPane questTabPane;
    @FXML private VBox activeQuestsBox;
    @FXML private VBox availableQuestsBox;
    @FXML private VBox completedQuestsBox;
    @FXML private Button closeButton;
    
    private Stage questLogStage;
    private QuestManager questManager;

    @FXML
    private void initialize() {
        closeButton.setOnAction(e -> close());
    }

    public void setQuestManager(QuestManager questManager) {
        this.questManager = questManager;
        populateQuests();
    }

    private void populateQuests() {
        populateActiveQuests();
        populateAvailableQuests();
        populateCompletedQuests();
    }

    private void populateActiveQuests() {
        activeQuestsBox.getChildren().clear();
        
        if (questManager.getActiveQuests().isEmpty()) {
            Label noQuests = new Label("No active quests");
            noQuests.setStyle("-fx-text-fill: #888; -fx-font-size: 14;");
            activeQuestsBox.getChildren().add(noQuests);
            return;
        }
        
        for (Questgiver quest : questManager.getActiveQuests()) {
            VBox questBox = createQuestBox(quest, "active");
            activeQuestsBox.getChildren().add(questBox);
        }
    }

    private void populateAvailableQuests() {
        availableQuestsBox.getChildren().clear();
        
        if (questManager.getAvailableQuests().isEmpty()) {
            Label noQuests = new Label("No available quests");
            noQuests.setStyle("-fx-text-fill: #888; -fx-font-size: 14;");
            availableQuestsBox.getChildren().add(noQuests);
            return;
        }
        
        for (Questgiver quest : questManager.getAvailableQuests()) {
            VBox questBox = createQuestBox(quest, "available");
            availableQuestsBox.getChildren().add(questBox);
        }
    }

    private void populateCompletedQuests() {
        completedQuestsBox.getChildren().clear();
        
        if (questManager.getCompletedQuests().isEmpty()) {
            Label noQuests = new Label("No completed quests");
            noQuests.setStyle("-fx-text-fill: #888; -fx-font-size: 14;");
            completedQuestsBox.getChildren().add(noQuests);
            return;
        }
        
        for (Questgiver quest : questManager.getCompletedQuests()) {
            VBox questBox = createQuestBox(quest, "completed");
            completedQuestsBox.getChildren().add(questBox);
        }
    }

    private VBox createQuestBox(Questgiver quest, String status) {
        VBox box = new VBox(8);
        box.setStyle("-fx-background-color: #333; -fx-padding: 15; -fx-border-color: #555; -fx-border-width: 2;");
        box.setMaxWidth(Double.MAX_VALUE);
        
        // Quest name
        Label nameLabel = new Label(quest.getQuestName());
        nameLabel.setStyle("-fx-text-fill: #ffa500; -fx-font-size: 18; -fx-font-weight: bold;");
        
        // Quest giver
        Label giverLabel = new Label("Quest Giver: " + quest.getName());
        giverLabel.setStyle("-fx-text-fill: white; -fx-font-size: 12;");
        
        // Quest description
        Label descLabel = new Label(quest.getQuestDescription());
        descLabel.setStyle("-fx-text-fill: #ccc; -fx-font-size: 14;");
        descLabel.setWrapText(true);
        
        // Reward
        Label rewardLabel = new Label("Reward: $" + quest.getReward());
        rewardLabel.setStyle("-fx-text-fill: #ffd700; -fx-font-size: 14; -fx-font-weight: bold;");
        
        box.getChildren().addAll(nameLabel, giverLabel, descLabel, rewardLabel);
        
        // Add action button based on status
        if (status.equals("available")) {
            Button acceptButton = new Button("Accept Quest");
            acceptButton.setStyle("-fx-background-color: #2d862d; -fx-text-fill: white; -fx-font-size: 12; -fx-padding: 8 20; -fx-cursor: hand;");
            acceptButton.setOnAction(e -> {
                questManager.acceptQuest(quest);
                populateQuests();
                game.utils.GameStateManager.getInstance().autoSave();
            });
            box.getChildren().add(acceptButton);
        } else if (status.equals("active")) {
            Label statusLabel = new Label("Status: IN PROGRESS");
            statusLabel.setStyle("-fx-text-fill: #ffaa00; -fx-font-size: 12; -fx-font-weight: bold;");
            box.getChildren().add(statusLabel);
        } else if (status.equals("completed")) {
            Label statusLabel = new Label("Status: COMPLETED");
            statusLabel.setStyle("-fx-text-fill: #00ff00; -fx-font-size: 12; -fx-font-weight: bold;");
            box.getChildren().add(statusLabel);
        }
        
        return box;
    }

    public void open() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/resources/QuestLog.fxml"));
            javafx.scene.Parent root = loader.load();

            QuestLogController controller = loader.getController();
            controller.setQuestManager(game.utils.GameStateManager.getInstance().getGameState().getQuestManager());

            questLogStage = new Stage();
            questLogStage.initOwner(game.MainApp.getPrimaryStage());
            questLogStage.setAlwaysOnTop(true);
            questLogStage.initModality(javafx.stage.Modality.APPLICATION_MODAL);
            
            javafx.scene.Scene scene = new javafx.scene.Scene(root);
            
            controller.questLogStage = questLogStage;
            
            questLogStage.setScene(scene);
            questLogStage.setTitle("Quest Log");
            questLogStage.setResizable(false);
            questLogStage.showAndWait();
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void close() {
        if (questLogStage != null) {
            questLogStage.close();
            questLogStage = null;
        }
    }
    
    public void toggle() {
        if (questLogStage != null && questLogStage.isShowing()) {
            close();
        } else {
            open();
        }
    }
}
