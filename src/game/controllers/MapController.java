package game.controllers;

import java.io.IOException;

import game.InputReciever;
import game.utils.GameStateManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.input.MouseEvent;
import javafx.scene.shape.Ellipse;
import javafx.stage.Stage;;

public class MapController  implements InputReciever {

    @FXML
    private Ellipse gymMarker;

    @FXML
    private Ellipse homeMarker;

    @FXML
    private Ellipse downtownMarker;

    @FXML
    private Ellipse mafiaHouseMarker;

    @FXML
    private Ellipse bossHouseMarker;
    private InputController inputController;

    @FXML
    public void initialize() {
        GameStateManager.getInstance().setCurrentLocation("Map");
        GameStateManager.getInstance().autoSave();

        if (HUDController.getInstance() != null) {
            HUDController.getInstance().updateHUD();
        }
        
        // Lock locations based on quest progress
        updateLockedLocations();

        // Get InputController from MainApp
        inputController = game.MainApp.getInputController();

        // Set up key listener when scene is ready
        homeMarker.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null && inputController != null) {
                newScene.setOnKeyPressed(event -> {
                    // Press ESC to open pause menu
                    if (event.getCode() == javafx.scene.input.KeyCode.ESCAPE) {
                        PauseMenuController.openPauseMenu();
                        event.consume();
                        return;
                    }
                    
                    // Cheat code: Press M to add $500
                    if (event.getCode() == javafx.scene.input.KeyCode.M) {
                        game.utils.GameState state = GameStateManager.getInstance().getGameState();
                        state.setMoney(state.getMoney() + 500);
                        GameStateManager.getInstance().autoSave();
                        if (HUDController.getInstance() != null) {
                            HUDController.getInstance().updateHUD();
                        }
                        System.out.println("Added $500! New balance: $" + state.getMoney());
                        event.consume();
                        return;
                    }
                    
                    // Press Q to open Quest Log
                    if (event.getCode() == javafx.scene.input.KeyCode.Q) {
                        game.MainApp.getQuestLogController().toggle();
                        event.consume();
                        return;
                    }
                    
                    inputController.handleKey(event);
                    event.consume();
                });
            }
        });
    }


    

    @FXML
    public void handleMarkerClicked(MouseEvent event) throws IOException {
        GameStateManager.getInstance().setCurrentLocation("Map");
        GameStateManager.getInstance().autoSave();
        Object source = event.getSource();
        
        game.utils.QuestManager qm = GameStateManager.getInstance().getGameState().getQuestManager();

        if (source == gymMarker) {
            System.out.println("GYM clicked!");
            Parent root = FXMLLoader.load(getClass().getResource("/resources/Gym.fxml"));
            Stage stage = (Stage) gymMarker.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setFullScreen(true);
        } else if (source == homeMarker) {
            System.out.println("HOME clicked!");
            Parent root = FXMLLoader.load(getClass().getResource("/resources/House.fxml"));
            Stage stage = (Stage) homeMarker.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setFullScreen(true);
        } else if (source == downtownMarker) {
            if (!qm.isQuestCompleted(game.utils.QuestManager.QUEST_MOM_TRAINING)) {
                showLockedMessage("Complete your mom's quest first!");
                return;
            }
            System.out.println("Downtown CLicked!");
            Parent root = FXMLLoader.load(getClass().getResource("/resources/Downtown.fxml"));
            Stage stage = (Stage) downtownMarker.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setFullScreen(true);
        } else if (source == mafiaHouseMarker) {
            if (!qm.isQuestCompleted(game.utils.QuestManager.QUEST_GUARD_DEFEATED)) {
                showLockedMessage("The Boss House guard blocks your path! Defeat them first.");
                return;
            }
            System.out.println("Mafia House Clicked!");
            Parent root = FXMLLoader.load(getClass().getResource("/resources/MafiaHouse.fxml"));
            Stage stage = (Stage) mafiaHouseMarker.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setFullScreen(true);
        } else if (source == bossHouseMarker) {
            System.out.println("Checking Boss House access...");
            System.out.println("Thug Key quest completed: " + qm.isQuestCompleted(game.utils.QuestManager.QUEST_THUG_KEY));
            if (!qm.isQuestCompleted(game.utils.QuestManager.QUEST_THUG_KEY)) {
                showLockedMessage("You need the Boss House key! Defeat the thug in the dark alley.");
                return;
            }
            System.out.println("Boss House clicked!");
            Parent root = FXMLLoader.load(getClass().getResource("/resources/BossHouse.fxml"));
            Stage stage = (Stage) bossHouseMarker.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setFullScreen(true);
        }
    }

    @FXML
    public void handleMarkerHover(MouseEvent event) {
        if (event.getSource() instanceof Ellipse marker) {
            marker.setFill(javafx.scene.paint.Color.web("#ffffff81"));
            marker.setStroke(javafx.scene.paint.Color.BLACK);
        }
    }

    @FXML
    public void handleMarkerExit(MouseEvent event) {
        if (event.getSource() instanceof Ellipse marker) {
            marker.setFill(javafx.scene.paint.Color.TRANSPARENT);
            marker.setStroke(javafx.scene.paint.Color.TRANSPARENT);
        }
    }

    private void updateLockedLocations() {
        game.utils.QuestManager qm = GameStateManager.getInstance().getGameState().getQuestManager();
        boolean downtownUnlocked = qm.isQuestCompleted(game.utils.QuestManager.QUEST_MOM_TRAINING);
        boolean bossHouseUnlocked = qm.isQuestCompleted(game.utils.QuestManager.QUEST_THUG_KEY);
        
        boolean mafiaHouseUnlocked = qm.isQuestCompleted(game.utils.QuestManager.QUEST_GUARD_DEFEATED);
        
        // Visual feedback for locked locations
        if (!downtownUnlocked) {
            downtownMarker.setOpacity(0.4);
        } else {
            downtownMarker.setOpacity(1.0);
        }
        
        if (!mafiaHouseUnlocked) {
            mafiaHouseMarker.setOpacity(0.4);
        } else {
            mafiaHouseMarker.setOpacity(1.0);
        }
        
        if (!bossHouseUnlocked) {
            bossHouseMarker.setOpacity(0.4);
        } else {
            bossHouseMarker.setOpacity(1.0);
        }
    }
    
    private void showLockedMessage(String message) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.WARNING);
        alert.setTitle("Location Locked");
        alert.setHeaderText(null);
        alert.setContentText(message);
        ((javafx.stage.Stage)alert.getDialogPane().getScene().getWindow()).setAlwaysOnTop(true);
        alert.show();
    }

    @Override
    public void setInputController(InputController inputController) {
        this.inputController = inputController;
        System.out.println("InputController set on MapController: " + (inputController != null));
    }
}