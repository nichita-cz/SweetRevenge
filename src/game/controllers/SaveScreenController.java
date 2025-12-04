package game.controllers;

import java.util.Optional;

import game.characters.mainCHaracter;
import game.utils.GameState;
import game.utils.GameStateManager;
import game.utils.SaveManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

// Controller for the Save Screen.
// Displays all 6 save slots, allows loading/deleting saves, and returning to main menu.
public class SaveScreenController {

    // FXML elements - linked to SaveScreen.fxml
    @FXML
    private Button backToMainMenu;
    
    @FXML
    private Pane slot1, slot2, slot3, slot4, slot5, slot6;  // The 6 save slot panels

    // Handle Back to Main Menu button click
    @FXML
    private void backToMainMenu() throws Exception {
        Parent root = FXMLLoader.load(getClass().getResource("/resources/MainMenu.fxml"));
        Stage stage = (Stage) backToMainMenu.getScene().getWindow();
        stage.setScene(new Scene(root));
    }   

    // Initialize the controller - called automatically after FXML is loaded.
    // Updates the display of all save slots.
    @FXML
    private void initialize() {
        System.out.println("SaveScreen loaded successfully!");
        updateSaveSlots();
    }
    
    // Update the visual display of all 6 save slots.
    // Green slots have saves (clickable), gray slots are empty.
    private void updateSaveSlots() {
        Pane[] slots = {slot1, slot2, slot3, slot4, slot5, slot6};
        
        // Loop through each save slot (1-6)
        for (int i = 0; i < slots.length; i++) {
            int slotNumber = i + 1;  // Slot numbers are 1-based
            Pane slot = slots[i];
            
            // Clear any existing content from the slot panel
            slot.getChildren().clear();
            
            // Create a label to display save information
            Label label = new Label();
            label.setLayoutX(20);
            label.setLayoutY(10);
            label.setStyle("-fx-text-fill: white; -fx-font-size: 14px;");
            
            // Check if this slot has a saved character
            if (SaveManager.slotHasSave(slotNumber)) {
                mainCHaracter character = SaveManager.loadCharacter(slotNumber);
                if (character != null) {
                    // Display character info
                    label.setText("Save " + slotNumber + "\n" + 
                                character.getName() + "\n" + 
                                "HP: " + character.getHealth());
                    
                    // Make slot clickable - load save when clicked
                    slot.setOnMouseClicked(e -> loadSave(slotNumber));
                    // Green background indicates save exists
                    slot.setStyle("-fx-background-color: #1a5c1a; -fx-background-radius: 10; -fx-cursor: hand;");
                    
                    // Add hover effect - lighter green on hover
                    slot.setOnMouseEntered(e -> slot.setStyle("-fx-background-color: #2a7c2a; -fx-background-radius: 10; -fx-cursor: hand;"));
                    slot.setOnMouseExited(e -> slot.setStyle("-fx-background-color: #1a5c1a; -fx-background-radius: 10; -fx-cursor: hand;"));
                } else {
                    // Save file exists but couldn't be loaded
                    label.setText("Save " + slotNumber + "\n[Corrupted]");
                }
            } else {
                // No save in this slot
                label.setText("Save " + slotNumber + "\n[Empty]");
                // Gray background for empty slots
                slot.setStyle("-fx-background-color: #333; -fx-background-radius: 10;");
            }
            
            // Add the label to the slot panel
            slot.getChildren().add(label);
        }
    }
    
    // Handle clicking on a save slot.
    // Shows options to load the character or delete the save.
    private void loadSave(int slot) {
        // Create confirmation dialog with 3 options
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Load Save");
        alert.setHeaderText("Load save from slot " + slot + "?");
        
        ButtonType loadButton = new ButtonType("Load");
        ButtonType deleteButton = new ButtonType("Delete");
        ButtonType cancelButton = new ButtonType("Cancel");
        
        alert.getButtonTypes().setAll(loadButton, deleteButton, cancelButton);
        
        Optional<ButtonType> result = alert.showAndWait();
        
        if (result.isPresent()) {
            if (result.get() == loadButton) {
                // Load game state from save file
                if (GameStateManager.getInstance().loadGameState(slot)) {
                    GameState gameState = GameStateManager.getInstance().getGameState();
                    String location = gameState.getCurrentLocation();
                    
                    // Navigate to the saved location
                    try {
                        String fxmlPath = getLocationFXML(location);
                        Parent root = FXMLLoader.load(getClass().getResource(fxmlPath));
                        Stage stage = (Stage) slot1.getScene().getWindow();
                        stage.setScene(new Scene(root));
                    } catch (Exception e) {
                        e.printStackTrace();
                        Alert error = new Alert(Alert.AlertType.ERROR);
                        error.setTitle("Load Error");
                        error.setContentText("Failed to load location: " + location);
                        error.showAndWait();
                    }
                } else {
                    Alert error = new Alert(Alert.AlertType.ERROR);
                    error.setTitle("Load Error");
                    error.setContentText("Failed to load save file!");
                    error.showAndWait();
                }
            } else if (result.get() == deleteButton) {
                // Delete the save file
                if (SaveManager.deleteSave(slot)) {
                    Alert info = new Alert(Alert.AlertType.INFORMATION);
                    info.setTitle("Deleted");
                    info.setHeaderText("Save deleted successfully");
                    ((javafx.stage.Stage)info.getDialogPane().getScene().getWindow()).setAlwaysOnTop(true);
                    info.showAndWait();
                    updateSaveSlots(); // Refresh the display to show slot is now empty
                }
            }
            // If cancel, do nothing
        }
    }
    
    // Convert location name to FXML file path
    private String getLocationFXML(String location) {
        switch (location) {
            case "House":
                return "/resources/House.fxml";
            case "Gym":
                return "/resources/Gym.fxml";
            case "Downtown":
                return "/resources/Downtown.fxml";
            case "MafiaHouse":
                return "/resources/MafiaHouse.fxml";
            case "Map":
            default:
                return "/resources/Map.fxml";
        }
    }
}
