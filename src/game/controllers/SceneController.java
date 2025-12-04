package game.controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.stage.Stage;

// Controller for the Main Menu screen.
// Handles navigation to other game screens and exiting the game.
public class SceneController {

    // FXML elements - linked to MainMenu.fxml buttons
    @FXML
    private Button startNewGame;

    @FXML
    private Button LoadSave;

    @FXML
    private Button goToSettings;

    @FXML
    private Button QUIT;

    // Start a new game - navigate to character creation screen
    @FXML
    private void startNewGame() throws Exception {
        System.out.println("Starting a NEW game...");
        Parent root = FXMLLoader.load(getClass().getResource("/resources/CreateCharacter.fxml"));
        Stage stage = (Stage) startNewGame.getScene().getWindow();
        stage.setScene(new Scene(root));
    }

    // Load a saved game - navigate to save selection screen
    @FXML
    private void LoadSave() throws Exception {
        Parent root = FXMLLoader.load(getClass().getResource("/resources/SaveScreen.fxml"));
        Stage stage = (Stage) LoadSave.getScene().getWindow();
        stage.setScene(new Scene(root));
    }   
    
    // Open settings screen (not yet implemented)
    @FXML
    private void goToSettings() {
        System.out.println("Opening Settings...");
        // TODO: switch to settings screen
    }

    // Exit the game completely
    @FXML
    private void QUIT() {
        System.out.println("Quitting...");
        System.exit(0);  // Terminate application
    }
}
