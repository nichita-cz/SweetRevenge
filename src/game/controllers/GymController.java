package game.controllers;

import game.characters.NPC;
import game.characters.mainCHaracter;
import game.utils.GameStateManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.shape.Ellipse;
import javafx.stage.Stage;

public class GymController {

    @FXML
    private Button openMap;
    
    @FXML
    private Ellipse coachEllipse;
    
    @FXML
    private Ellipse trainingEquipmentEllipse;
    
    private NPC coach;

 @FXML 
    private InputController inputController;

        public void initialize() {
        GameStateManager.getInstance().setCurrentLocation("Gym");
        GameStateManager.getInstance().autoSave();

        if (HUDController.getInstance() != null) {
            HUDController.getInstance().updateHUD();
        }
        
        // Initialize coach NPC using Trainer subclass
        coach = new game.characters.Trainer(
            "Coach Bruno",
            "Coach",
            "Keep training and you'll manage to do everything! Remember, champions are made in the gym. Every rep, every set, every drop of sweat brings you closer to your goals. Don't give up!",
            5,
            null
        );

        // Get InputController from MainApp
        inputController = game.MainApp.getInputController();

        // Set up key listener when scene is ready
        openMap.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                newScene.setOnKeyPressed(event -> {
                    // Press ESC to open pause menu
                    if (event.getCode() == javafx.scene.input.KeyCode.ESCAPE) {
                        PauseMenuController.openPauseMenu();
                        event.consume();
                        return;
                    }
                    
                    // Press I to open inventory
                    if (event.getCode() == javafx.scene.input.KeyCode.I) {
                        game.MainApp.getInventoryController().open();
                        event.consume();
                        return;
                    }
                    
                    // Press Q to open Quest Log
                    if (event.getCode() == javafx.scene.input.KeyCode.Q) {
                        game.MainApp.getQuestLogController().toggle();
                        event.consume();
                        return;
                    }
                    
                    if (inputController != null) {
                        inputController.handleKey(event);
                    }
                    event.consume();
                });
            }
        });
    }


    @FXML
    private void openMap() throws Exception {
        GameStateManager.getInstance().setCurrentLocation("Gym");
        GameStateManager.getInstance().autoSave();
        Parent root = FXMLLoader.load(getClass().getResource("/resources/Map.fxml"));
        Stage stage = (Stage) openMap.getScene().getWindow();
        stage.setScene(new Scene(root));
        stage.setFullScreen(true);
    }
    
    @FXML
    private void handleCoachClicked() {
        NPCDialogController.openDialog(coach);
    }
    
    @FXML
    private void handleCoachHover() {
        coachEllipse.setFill(javafx.scene.paint.Color.web("#ffcc0055"));
        coachEllipse.setStroke(javafx.scene.paint.Color.GOLD);
    }
    
    @FXML
    private void handleCoachExit() {
        coachEllipse.setFill(javafx.scene.paint.Color.TRANSPARENT);
        coachEllipse.setStroke(javafx.scene.paint.Color.TRANSPARENT);
    }
    
    @FXML
    private void handleTrainingClicked() {
        mainCHaracter player = GameStateManager.getInstance().getCharacter();
        
        // Increase power by 2
        int currentPower = player.getStrength();
        player.setStrength(currentPower + 2);
        
        // Complete mom's quest if active
        game.utils.QuestManager questManager = GameStateManager.getInstance().getGameState().getQuestManager();
        questManager.completeQuestByName(game.utils.QuestManager.QUEST_MOM_TRAINING);
        
        // Save and update HUD
        GameStateManager.getInstance().autoSave();
        if (HUDController.getInstance() != null) {
            HUDController.getInstance().updateHUD();
        }
        
        // Show feedback
        showTrainingFeedback(player.getStrength());
    }
    
    @FXML
    private void handleTrainingHover() {
        trainingEquipmentEllipse.setFill(javafx.scene.paint.Color.web("#ff000055"));
        trainingEquipmentEllipse.setStroke(javafx.scene.paint.Color.RED);
    }
    
    @FXML
    private void handleTrainingExit() {
        trainingEquipmentEllipse.setFill(javafx.scene.paint.Color.TRANSPARENT);
        trainingEquipmentEllipse.setStroke(javafx.scene.paint.Color.TRANSPARENT);
    }
    
    private void showTrainingFeedback(int newStrength) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION);
        alert.setTitle("Training Complete");
        alert.setHeaderText(null);
        alert.setContentText(String.format("You trained hard! Strength increased by 2!\nCurrent Strength: %d", newStrength));
        alert.show();
    }
}
