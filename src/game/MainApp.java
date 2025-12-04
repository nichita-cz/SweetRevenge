package game;

import game.controllers.InputController;
import game.controllers.InventoryController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.stage.Screen;
import javafx.stage.Stage;

// Main application entry point for Sweet Revenge game.
// Sets up the JavaFX window and loads the main menu.
public class MainApp extends Application {

    private static Stage primaryStage;
    private static InputController inputController;
    private static InventoryController inventoryController;
    private static game.controllers.WeaponShopController weaponShopController;
    private static game.controllers.FoodShopController foodShopController;
    private static game.controllers.QuestLogController questLogController;
    private static MediaPlayer backgroundMusicPlayer;


    // Start the JavaFX application
    @Override
    public void start(Stage stage) throws Exception {

        primaryStage = stage;
        // Set the main game stage for PauseMenuController
        game.controllers.PauseMenuController.setMainGameStage(stage);

        inventoryController = new InventoryController();
        weaponShopController = new game.controllers.WeaponShopController();
        foodShopController = new game.controllers.FoodShopController();
        questLogController = new game.controllers.QuestLogController();
        inputController = new InputController(inventoryController);
        
        // Debug: print FXML resource location
        System.out.println(getClass().getResource("/resources/MainMenu.fxml"));

       loadScene(stage, "/resources/MainMenu.fxml");

        // Fullscreen setup - use entire screen
        javafx.geometry.Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
        stage.setX(screenBounds.getMinX());
        stage.setY(screenBounds.getMinY());
        stage.setWidth(screenBounds.getWidth());
        stage.setHeight(screenBounds.getHeight());
        stage.setFullScreen(true);
        stage.setFullScreenExitHint("");  // Hide "Press ESC to exit" message

        // Start background music
        playBackgroundMusic();

        stage.show();
    }

    // Initialize and play background music on loop
    private static void playBackgroundMusic() {
        try {
            // Load your music file from resources (add your .mp3 file to src/resources/)
            String musicFile = MainApp.class.getResource("/resources/background_music.mp3").toExternalForm();
            Media sound = new Media(musicFile);
            backgroundMusicPlayer = new MediaPlayer(sound);
            backgroundMusicPlayer.setCycleCount(MediaPlayer.INDEFINITE); // Loop forever
            backgroundMusicPlayer.setVolume(0.3); // 30% volume (adjust as needed)
            backgroundMusicPlayer.play();
        } catch (Exception e) {
            System.out.println("Could not load background music: " + e.getMessage());
        }
    }

    // Stop background music
    public static void stopBackgroundMusic() {
        if (backgroundMusicPlayer != null) {
            backgroundMusicPlayer.stop();
        }
    }

    // Pause background music
    public static void pauseBackgroundMusic() {
        if (backgroundMusicPlayer != null) {
            backgroundMusicPlayer.pause();
        }
    }

    // Resume background music
    public static void resumeBackgroundMusic() {
        if (backgroundMusicPlayer != null) {
            backgroundMusicPlayer.play();
        }
    }

    // Set music volume (0.0 to 1.0)
    public static void setMusicVolume(double volume) {
        if (backgroundMusicPlayer != null) {
            backgroundMusicPlayer.setVolume(volume);
        }
    }

    // Get the primary stage
    public static Stage getPrimaryStage() {
        return primaryStage;
    }

    // Get the global InputController instance
    public static InputController getInputController() {
        return inputController;
    }
    
    // Get the global InventoryController instance
    public static InventoryController getInventoryController() {
        return inventoryController;
    }
    
    // Get the global WeaponShopController instance
    public static game.controllers.WeaponShopController getWeaponShopController() {
        return weaponShopController;
    }
    
    // Get the global FoodShopController instance
    public static game.controllers.FoodShopController getFoodShopController() {
        return foodShopController;
    }
    
    // Get the global QuestLogController instance
    public static game.controllers.QuestLogController getQuestLogController() {
        return questLogController;
    }

    // Main entry point - launches the JavaFX application
    public static void main(String[] args) {

        launch(args);
        }
    
    private void loadScene(Stage stage, String fxmlPath) throws Exception {
    FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
    javafx.scene.Parent root = loader.load();
    javafx.scene.Scene scene = new javafx.scene.Scene(root);

    Object controller = loader.getController();

    // Give the InputController to any controller that needs it
    if (controller instanceof InputReciever) {
        ((InputReciever) controller).setInputController(inputController);
    }

    // Give MainApp reference to controllers that need scene switching
    if (controller instanceof SceneSwitcher) {
        ((SceneSwitcher) controller).setMainApp(this);
    }

    stage.setScene(scene);
}
}
