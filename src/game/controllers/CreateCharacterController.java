package game.controllers;

import java.io.IOException;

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
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

// Controller for the Character Creation screen.
// Handles character creation form with visual character selection and stat display.
public class CreateCharacterController {

    // FXML elements - linked to CreateCharacter.fxml
    @FXML
    private TextField nameField;

    @FXML
    private Button createBtn;

    @FXML
    private Button backBtn;

    // Character card containers
    @FXML
    private VBox boxerCard, assassinCard, streetfighterCard, warriorCard, brawlerCard;

    // Character portrait images
    @FXML
    private ImageView boxerImage, assassinImage, streetfighterImage, warriorImage, brawlerImage;

    // Selected character preview
    @FXML
    private ImageView selectedCharacterImage;
    @FXML
    private Label selectedClassName, selectedClassHP, selectedClassSTR, selectedClassPower;

    // Currently selected class
    private String selectedClass = null;

    // Initialize the controller - called automatically after FXML is loaded.
    @FXML
    public void initialize() {
        // Load character portraits
        loadCharacterImages();
    }

    // Load character portrait images
    private void loadCharacterImages() {
        try {
            boxerImage.setImage(new Image(getClass().getResourceAsStream("/images/boxer.png")));
            assassinImage.setImage(new Image(getClass().getResourceAsStream("/images/assassin.png")));
            streetfighterImage.setImage(new Image(getClass().getResourceAsStream("/images/streetfighter.png")));
            warriorImage.setImage(new Image(getClass().getResourceAsStream("/images/warrior.png")));
            brawlerImage.setImage(new Image(getClass().getResourceAsStream("/images/brawler.png")));
        } catch (Exception e) {
            System.out.println("Character images not found. Using placeholders.");
        }
    }

    // Character selection handlers
    @FXML
    private void selectBoxer() {
        selectCharacter("Boxer", 100, 15, "Punch", boxerCard);
    }

    @FXML
    private void selectAssassin() {
        selectCharacter("Assassin", 80, 20, "Stealth", assassinCard);
    }

    @FXML
    private void selectStreetFighter() {
        selectCharacter("Street Fighter", 90, 18, "Combo", streetfighterCard);
    }

    @FXML
    private void selectWarrior() {
        selectCharacter("Warrior", 120, 12, "Shield", warriorCard);
    }

    @FXML
    private void selectBrawler() {
        selectCharacter("Brawler", 110, 16, "Rage", brawlerCard);
    }

    // Update selected character display and highlight
    private void selectCharacter(String className, int hp, int str, String power, VBox selectedCard) {
        selectedClass = className;

        // Reset all card styles
        boxerCard.setStyle("-fx-background-color: #222; -fx-background-radius: 10; -fx-padding: 15; -fx-cursor: hand;");
        assassinCard.setStyle("-fx-background-color: #222; -fx-background-radius: 10; -fx-padding: 15; -fx-cursor: hand;");
        streetfighterCard.setStyle("-fx-background-color: #222; -fx-background-radius: 10; -fx-padding: 15; -fx-cursor: hand;");
        warriorCard.setStyle("-fx-background-color: #222; -fx-background-radius: 10; -fx-padding: 15; -fx-cursor: hand;");
        brawlerCard.setStyle("-fx-background-color: #222; -fx-background-radius: 10; -fx-padding: 15; -fx-cursor: hand;");

        // Highlight selected card
        selectedCard.setStyle("-fx-background-color: #1a5c1a; -fx-background-radius: 10; -fx-padding: 15; -fx-cursor: hand; -fx-border-color: cyan; -fx-border-width: 3; -fx-border-radius: 10;");

        // Update preview
        selectedClassName.setText("Class: " + className);
        selectedClassHP.setText("Health: " + hp);
        selectedClassSTR.setText("Strength: " + str);
        selectedClassPower.setText("Power: " + power);

        // Update preview image
        try {
            String imagePath = "/images/" + className.toLowerCase().replace(" ", "") + ".png";
            selectedCharacterImage.setImage(new Image(getClass().getResourceAsStream(imagePath)));
        } catch (Exception e) {
            System.out.println("Preview image not found for " + className);
        }
    }

    // Handle the Create button click.
    // Validates input, creates a new character, and saves to next available slot.
    @FXML
    private void handleCreate() throws IOException {
        String name = nameField.getText();

        // Validate that all fields are filled
        if (name.isEmpty() || selectedClass == null) {
            showAlert("Error", "Please enter a name and select a character class!");
            return;
        }

        // Get stats based on selected class
        int health = getClassHealth(selectedClass);
        int strength = getClassStrength(selectedClass);

        // Create the character with class-specific stats
        mainCHaracter newCharacter = new mainCHaracter(name, health, strength, selectedClass);

        if(selectedClass.equals("Boxer")){
            newCharacter.addToInventory(new game.objects.Weapon("BoxingGloves", 10, 0.15));
            newCharacter.addToInventory(new game.objects.Food("ProteinShake", 20, 5));
        }else if(selectedClass.equals("Assassin")){
            newCharacter.addToInventory(new game.objects.Weapon("Dagger", 12, 0.25));
            newCharacter.addToInventory(new game.objects.Food("EnergyBar", 15, 7));
        } else if (selectedClass.equals("Street Fighter")){
            newCharacter.addToInventory(new game.objects.Weapon("BrassKnuckles", 11, 0.20));
            newCharacter.addToInventory(new game.objects.Food("PowerDrink", 18, 6));

        } else if(selectedClass.equals("Warrior")){
            newCharacter.addToInventory(new game.objects.Weapon("Sword", 15, 0.10));
            newCharacter.addToInventory(new game.objects.Food("HealthPotion", 25, 4));
        } else if(selectedClass.equals("Brawler")){
            newCharacter.addToInventory(new game.objects.Weapon("Hammer", 14, 0.12));
            newCharacter.addToInventory(new game.objects.Food("StaminaSnack", 17, 5));
        }  
        
        // Find next available save slot (1-6)
        int slot = SaveManager.getNextAvailableSlot();
        
        // Check if all save slots are full
        if (slot == -1) {
            showAlert("Error", "All save slots are full! Please delete a save first.");
            return;
        }
        
        // Create new game state
        GameState gameState = new GameState(newCharacter, "House", 500);
        GameStateManager.getInstance().setGameState(gameState);
        GameStateManager.getInstance().setCurrentSaveSlot(slot);
        
        // Attempt to save game state to file
        boolean saved = SaveManager.saveGame(gameState, slot);
        
        if (saved) {
            showAlert("Success", "Character created and saved to slot " + slot + "!");
            Parent root = FXMLLoader.load(getClass().getResource("/resources/House.fxml"));
            Stage stage = (Stage) createBtn.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setFullScreen(true);
        } else {
            showAlert("Error", "Failed to save character!");
        }
    }

    // Get health based on class
    private int getClassHealth(String className) {
        switch (className) {
            case "Boxer": return 100;
            case "Assassin": return 80;
            case "Street Fighter": return 90;
            case "Warrior": return 120;
            case "Brawler": return 110;
            default: return 100;
        }
    }

    // Get strength based on class
    private int getClassStrength(String className) {
        switch (className) {
            case "Boxer": 
                 return 15;

            case "Assassin": return 20;
            case "Street Fighter": return 18;
            case "Warrior": return 12;
            case "Brawler": return 16;
            default: return 10;
        }
    }
    
    // Display an alert dialog to the user
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        ((javafx.stage.Stage)alert.getDialogPane().getScene().getWindow()).setAlwaysOnTop(true);
        alert.showAndWait();
    }

    // Handle the Back button click - return to main menu
    @FXML
    private void handleBack() throws Exception {
        System.out.println("Back to main menu");
        Parent root = FXMLLoader.load(getClass().getResource("/resources/MainMenu.fxml"));
        Stage stage = (Stage) backBtn.getScene().getWindow();
        stage.setScene(new Scene(root));
        stage.setFullScreen(true);
    }
}