package game.controllers;

import java.io.IOException;

import game.utils.GameStateManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class PauseMenuController {

    @FXML
    private Button resumeButton;
    
    @FXML
    private Button saveButton;
    
    @FXML
    private Button settingsButton;
    
    @FXML
    private Button mainMenuButton;
    
    private Stage pauseStage;
    private static Stage mainGameStage;
    private static PauseMenuController instance;
    
    public void initialize() {
        instance = this;
    }
    
    public static void setMainGameStage(Stage stage) {
        mainGameStage = stage;
    }
    
    public static PauseMenuController getInstance() {
        return instance;
    }
    
    public void setPauseStage(Stage stage) {
        this.pauseStage = stage;
    }
    
    /**
     * Opens the pause menu as a modal dialog
     */
    public static void openPauseMenu() {
        try {
            FXMLLoader loader = new FXMLLoader(PauseMenuController.class.getResource("/resources/PauseMenu.fxml"));
            Parent root = loader.load();
            
            PauseMenuController controller = loader.getController();
            
            Stage pauseStage = new Stage();
            if (game.MainApp.getPrimaryStage() != null) {
                pauseStage.initOwner(game.MainApp.getPrimaryStage());
            }
            pauseStage.setAlwaysOnTop(true);
            pauseStage.initModality(Modality.APPLICATION_MODAL);
            pauseStage.setTitle("Game Paused");
            pauseStage.setScene(new Scene(root, 600, 500));
            pauseStage.setResizable(false);
            
            controller.setPauseStage(pauseStage);
            
            // Close pause menu when ESC is pressed
            pauseStage.getScene().setOnKeyPressed(event -> {
                if (event.getCode() == javafx.scene.input.KeyCode.ESCAPE) {
                    pauseStage.close();
                }
            });
            
            pauseStage.showAndWait();
            
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Failed to load pause menu: " + e.getMessage());
        }
    }
    
    @FXML
    private void resumeGame() {
        if (pauseStage != null) {
            pauseStage.close();
        }
    }
    
    @FXML
    private void saveGame() {
        boolean success = GameStateManager.getInstance().autoSave();
        
        if (success) {
            // Show success message
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Game Saved");
            alert.setHeaderText(null);
            alert.setContentText("Your game has been saved successfully!");
            ((javafx.stage.Stage)alert.getDialogPane().getScene().getWindow()).setAlwaysOnTop(true);
            alert.showAndWait();
            
            // Update HUD to show saved state
            if (HUDController.getInstance() != null) {
                HUDController.getInstance().updateHUD();
            }
        } else {
            // Show error message
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Save Failed");
            alert.setHeaderText("Failed to save game");
            alert.setContentText("No active save slot or game state available.");
            ((javafx.stage.Stage)alert.getDialogPane().getScene().getWindow()).setAlwaysOnTop(true);
            alert.showAndWait();
        }
    }
    
    @FXML
    private void openSettings() {
        try {
            // Close pause menu
            if (pauseStage != null) {
                pauseStage.close();
            }
            
            // Open settings in a new modal window
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/resources/Settings.fxml"));
            Parent root = loader.load();
            
            Stage settingsStage = new Stage();
            settingsStage.initModality(Modality.APPLICATION_MODAL);
            settingsStage.setTitle("Settings");
            settingsStage.setScene(new Scene(root));
            settingsStage.setResizable(false);
            settingsStage.showAndWait();
            
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Failed to load settings: " + e.getMessage());
        }
    }
    
    @FXML
    private void goToMainMenu() {
        // Confirm before going to main menu
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Return to Main Menu");
        alert.setHeaderText("Return to Main Menu?");
        alert.setContentText("Any unsaved progress will be lost. Do you want to save before leaving?");
        
        ButtonType saveAndExit = new ButtonType("Save & Exit");
        ButtonType exitWithoutSaving = new ButtonType("Exit Without Saving");
        ButtonType cancel = new ButtonType("Cancel", ButtonType.CANCEL.getButtonData());
        
        alert.getButtonTypes().setAll(saveAndExit, exitWithoutSaving, cancel);
        ((javafx.stage.Stage)alert.getDialogPane().getScene().getWindow()).setAlwaysOnTop(true);
        
        alert.showAndWait().ifPresent(response -> {
            if (response == saveAndExit) {
                // Save game first
                boolean success = GameStateManager.getInstance().autoSave();
                if (success) {
                    returnToMainMenu();
                } else {
                    Alert errorAlert = new Alert(Alert.AlertType.ERROR);
                    errorAlert.setTitle("Save Failed");
                    errorAlert.setContentText("Failed to save game. Still exit?");
                    ((javafx.stage.Stage)errorAlert.getDialogPane().getScene().getWindow()).setAlwaysOnTop(true);
                    errorAlert.showAndWait().ifPresent(r -> {
                        if (r == ButtonType.OK) {
                            returnToMainMenu();
                        }
                    });
                }
            } else if (response == exitWithoutSaving) {
                returnToMainMenu();
            }
            // If cancel, do nothing (pause menu stays open)
        });
    }
    
    private void returnToMainMenu() {
        try {
            // Close pause menu
            if (pauseStage != null) {
                pauseStage.close();
            }
            
            // Load main menu
            Parent root = FXMLLoader.load(getClass().getResource("/resources/MainMenu.fxml"));
            
            // Use the main game stage
            if (mainGameStage != null) {
                mainGameStage.setScene(new Scene(root));
                mainGameStage.setFullScreen(false);
                mainGameStage.centerOnScreen();
            } else {
                System.err.println("Main game stage not set!");
            }
            
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Failed to load main menu: " + e.getMessage());
        }
    }
}
