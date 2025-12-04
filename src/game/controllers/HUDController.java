package game.controllers;

import game.utils.GameState;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class HUDController {

    private static HUDController instance;

    @FXML
    private ImageView avatarImage;
    @FXML
    private Label healthLabel;
    @FXML
    private Label strengthLabel;
    @FXML
    private Label moneyLabel;
    @FXML
    private Label locationLabel;

    public void initialize() {
        instance = this;
        updateHUD();
    }

    public static HUDController getInstance() {
        return instance;
    }

    public void updateHUD() {
        game.utils.GameStateManager manager = game.utils.GameStateManager.getInstance();
        GameState state = manager.getGameState();

        if (state != null && state.getCharacter() != null) {
            healthLabel.setText("HP: " + state.getCharacter().getHealth());
            strengthLabel.setText("STR: " + state.getCharacter().getStrength());
            moneyLabel.setText("$ " + state.getMoney());
            
            // Load character avatar
            try {
                String avatarPath = state.getCharacter().getAvatarPath();
                if (avatarPath != null) {
                    avatarImage.setImage(new Image(getClass().getResourceAsStream(avatarPath)));
                }
            } catch (Exception e) {
                System.out.println("Avatar image not found, using default");
            }
        } else {
            healthLabel.setText("HP: --");
            strengthLabel.setText("STR: --");
            moneyLabel.setText("$ 0");
        }

        // Update location from GameStateManager
        String currentLocation = manager.getCurrentLocation();
        locationLabel.setText("Location: " + (currentLocation != null ? currentLocation : "Unknown"));
    }
}