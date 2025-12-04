package game.controllers;

import game.characters.Ally;
import game.characters.Informant;
import game.characters.NPC;
import game.characters.Questgiver;
import game.characters.ShopKeeper;
import game.characters.Trainer;
import game.utils.GameStateManager;
import game.utils.QuestManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

public class NPCDialogController {

    @FXML
    private ImageView npcImage;
    @FXML
    private Label npcNameLabel;
    @FXML
    private Label npcRoleLabel;
    @FXML
    private Label dialogueLabel;
    @FXML
    private HBox buttonBox;
    @FXML
    private Button closeButton;

    private Stage dialogStage;
    private NPC currentNPC;

    @FXML
    private void initialize() {
        closeButton.setOnAction(e -> close());
    }

    public void setNPC(NPC npc) {
        this.currentNPC = npc;
        displayNPC();
    }

    private void displayNPC() {
        npcNameLabel.setText(currentNPC.getName());
        npcRoleLabel.setText(currentNPC.getRole());
        dialogueLabel.setText(currentNPC.getDialogue());

        // Load NPC image
        try {
            if (currentNPC.getImagePath() != null
                    && getClass().getResourceAsStream(currentNPC.getImagePath()) != null) {
                npcImage.setImage(new Image(getClass().getResourceAsStream(currentNPC.getImagePath())));
            }
        } catch (Exception e) {
            System.out.println("NPC image not found, using placeholder");
        }

        // Add specific buttons based on NPC type
        if (currentNPC instanceof Questgiver) {
            addQuestgiverButtons((Questgiver) currentNPC);
        } else if (currentNPC instanceof ShopKeeper) {
            addShopKeeperButtons((ShopKeeper) currentNPC);
        } else if (currentNPC instanceof Trainer) {
            addTrainerButtons((Trainer) currentNPC);
        } else if (currentNPC instanceof Ally) {
            addAllyButtons((Ally) currentNPC);
        } else if (currentNPC instanceof Informant) {
            addInformantButtons((Informant) currentNPC);
        }
    }

    private void addQuestgiverButtons(Questgiver questgiver) {
        QuestManager qm = GameStateManager.getInstance().getGameState().getQuestManager();

        if (qm.isQuestCompleted(questgiver.getQuestName())) {
            // Quest already completed
            dialogueLabel.setText("Thank you for your help!");
        } else if (qm.isQuestActive(questgiver.getQuestName())) {
            // Quest is active
            Button completeButton = new Button("Complete Quest");
            completeButton.setStyle(
                    "-fx-background-color: #2d862d; -fx-text-fill: white; -fx-font-size: 14; -fx-padding: 10 30; -fx-cursor: hand;");
            completeButton.setOnAction(e -> {
                qm.completeQuest(questgiver);
                if (HUDController.getInstance() != null) {
                    HUDController.getInstance().updateHUD();
                }
                close();
            });
            buttonBox.getChildren().add(0, completeButton);
        } else {
            // Quest available
            Button acceptButton = new Button("Accept Quest");
            acceptButton.setStyle(
                    "-fx-background-color: #2d862d; -fx-text-fill: white; -fx-font-size: 14; -fx-padding: 10 30; -fx-cursor: hand;");
            acceptButton.setOnAction(e -> {
                qm.acceptQuest(questgiver);
                GameStateManager.getInstance().autoSave();
                close();
            });
            buttonBox.getChildren().add(0, acceptButton);
        }
    }

    private void addShopKeeperButtons(ShopKeeper shopkeeper) {
        Button shopButton = new Button("Open Shop");
        shopButton.setStyle(
                "-fx-background-color: #2d862d; -fx-text-fill: white; -fx-font-size: 14; -fx-padding: 10 30; -fx-cursor: hand;");
        shopButton.setOnAction(e -> {
            close();
            if (shopkeeper.getShopType().equals("weapon")) {
                game.MainApp.getWeaponShopController().open();
            } else if (shopkeeper.getShopType().equals("food")) {
                game.MainApp.getFoodShopController().open();
            }
        });
        buttonBox.getChildren().add(0, shopButton);
    }

    private void addTrainerButtons(Trainer trainer) {
        Button trainButton = new Button("Train (+" + trainer.getBoost() + " Strength)");
        trainButton.setStyle(
                "-fx-background-color: #2d862d; -fx-text-fill: white; -fx-font-size: 14; -fx-padding: 10 30; -fx-cursor: hand;");
        trainButton.setOnAction(e -> {
            game.characters.mainCHaracter player = GameStateManager.getInstance().getCharacter();
            player.setStrength(player.getStrength() + trainer.getBoost());
            GameStateManager.getInstance().autoSave();
            QuestManager questManager = GameStateManager.getInstance().getGameState().getQuestManager();
            questManager.completeQuestByName(QuestManager.QUEST_TRAIN_AT_GYM);
            if (HUDController.getInstance() != null) {
                HUDController.getInstance().updateHUD();
            }
            close();
        });
        buttonBox.getChildren().add(0, trainButton);
    }

    private void addAllyButtons(Ally ally) {
        Button supportButton = new Button("Get Support");
        supportButton.setStyle(
                "-fx-background-color: #2d862d; -fx-text-fill: white; -fx-font-size: 14; -fx-padding: 10 30; -fx-cursor: hand;");
        supportButton.setOnAction(e -> {
            game.characters.mainCHaracter player = GameStateManager.getInstance().getCharacter();

            switch (ally.getSupportType().toLowerCase()) {
                case "strength":
                    player.setStrength(player.getStrength() + ally.getSupportBonus());
                    break;
                case "health":
                    player.setHealth(player.getHealth() + ally.getSupportBonus());
                    break;
                case "money":
                    game.utils.GameState state = GameStateManager.getInstance().getGameState();
                    state.setMoney(state.getMoney() + ally.getSupportBonus());
                    break;
            }

            GameStateManager.getInstance().autoSave();
            if (HUDController.getInstance() != null) {
                HUDController.getInstance().updateHUD();
            }
            close();
        });
        buttonBox.getChildren().add(0, supportButton);
    }

    private void addInformantButtons(Informant informant) {
        Button infoButton = new Button("Get Information");
        infoButton.setStyle(
                "-fx-background-color: #2d862d; -fx-text-fill: white; -fx-font-size: 14; -fx-padding: 10 30; -fx-cursor: hand;");
        infoButton.setOnAction(e -> {
            dialogueLabel.setText(informant.getInformation());
        });
        buttonBox.getChildren().add(0, infoButton);
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        ((javafx.stage.Stage)alert.getDialogPane().getScene().getWindow()).setAlwaysOnTop(true);
        alert.showAndWait();
    }

    public void open() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/resources/NPCDialog.fxml"));
            javafx.scene.Parent root = loader.load();

            NPCDialogController controller = loader.getController();
            controller.setNPC(this.currentNPC);

            dialogStage = new Stage();
            if (game.MainApp.getPrimaryStage() != null) {
                dialogStage.initOwner(game.MainApp.getPrimaryStage());
            }
            dialogStage.setAlwaysOnTop(true);
            dialogStage.initModality(javafx.stage.Modality.APPLICATION_MODAL);
            javafx.scene.Scene scene = new javafx.scene.Scene(root);

            controller.dialogStage = dialogStage;

            dialogStage.setScene(scene);
            dialogStage.setTitle("Talking to " + currentNPC.getName());
            dialogStage.setResizable(false);
            dialogStage.showAndWait();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void close() {
        if (dialogStage != null) {
            dialogStage.close();
            dialogStage = null;
        }
    }

    // Static method to open dialog for any NPC
    public static void openDialog(NPC npc) {
        NPCDialogController controller = new NPCDialogController();
        controller.currentNPC = npc;
        controller.open();
    }
}
