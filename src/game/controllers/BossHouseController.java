package game.controllers;

import game.utils.GameStateManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.shape.Ellipse;
import javafx.stage.Stage;

public class BossHouseController {
    @FXML
    private Button openMap;
    
    @FXML
    private Ellipse guardFightEllipse;

 @FXML 
    private InputController inputController;

        public void initialize() {
        GameStateManager.getInstance().setCurrentLocation("BossHouse");
        GameStateManager.getInstance().autoSave();

        if (HUDController.getInstance() != null) {
            HUDController.getInstance().updateHUD();
        }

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
        Parent root = FXMLLoader.load(getClass().getResource("/resources/Map.fxml"));
        Stage stage = (Stage) openMap.getScene().getWindow();
        stage.setScene(new Scene(root));
        stage.setFullScreen(true);
    }
    
    @FXML
    private void startGuardFight() throws Exception {
        GameStateManager.getInstance().setCurrentLocation("BossHouse_Guard");
        GameStateManager.getInstance().autoSave();
        Parent root = FXMLLoader.load(getClass().getResource("/resources/Fight.fxml"));
        Stage stage = (Stage) guardFightEllipse.getScene().getWindow();
        stage.setScene(new Scene(root));
        stage.setFullScreen(true);
    }
    
    @FXML
    private void handleGuardFightHover() {
        guardFightEllipse.setFill(javafx.scene.paint.Color.web("#ff000055"));
        guardFightEllipse.setStroke(javafx.scene.paint.Color.RED);
    }
    
    @FXML
    private void handleGuardFightExit() {
        guardFightEllipse.setFill(javafx.scene.paint.Color.TRANSPARENT);
        guardFightEllipse.setStroke(javafx.scene.paint.Color.TRANSPARENT);
    }

}
