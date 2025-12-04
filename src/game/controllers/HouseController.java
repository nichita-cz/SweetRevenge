package game.controllers;

import game.characters.Questgiver;
import game.utils.GameStateManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.shape.Ellipse;
import javafx.stage.Stage;

public class HouseController {

    @FXML
    private Button openMap;
    
    @FXML
    private Ellipse momEllipse;
    
    private Questgiver mom;

    @FXML 
    private InputController inputController;

        public void initialize() {
        GameStateManager.getInstance().setCurrentLocation("House");
        GameStateManager.getInstance().autoSave();

        if (HUDController.getInstance() != null) {
            HUDController.getInstance().updateHUD();
        }
        
        // Create mom with updated dialog
        mom = new Questgiver(
            "Mom",
            "Go train at the gym if you want to save the city! You need to be strong enough to face the dangers out there. Press Q to open your quest list.",
            game.utils.QuestManager.QUEST_MOM_TRAINING,
            "Train at the gym to show you're ready to save the city.",
            0,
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
        GameStateManager.getInstance().setCurrentLocation("House");
        GameStateManager.getInstance().autoSave();
        Parent root = FXMLLoader.load(getClass().getResource("/resources/Map.fxml"));
        Stage stage = (Stage) openMap.getScene().getWindow();
        stage.setScene(new Scene(root));
        stage.setFullScreen(true);
    }
    
    @FXML
    private void handleMomClicked() {
        NPCDialogController.openDialog(mom);
    }
    
    @FXML
    private void handleMomHover() {
        momEllipse.setFill(javafx.scene.paint.Color.web("#ffcc0055"));
        momEllipse.setStroke(javafx.scene.paint.Color.GOLD);
    }
    
    @FXML
    private void handleMomExit() {
        momEllipse.setFill(javafx.scene.paint.Color.TRANSPARENT);
        momEllipse.setStroke(javafx.scene.paint.Color.TRANSPARENT);
    }
}