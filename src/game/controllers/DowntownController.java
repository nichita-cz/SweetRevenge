package game.controllers;

import game.characters.Informant;
import game.characters.ShopKeeper;
import game.utils.GameStateManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.shape.Ellipse;
import javafx.stage.Stage;

public class DowntownController {


    @FXML
    private Button openMap;
    
    @FXML
    private Ellipse weaponShopEllipse;
    
    @FXML
    private Ellipse foodShopEllipse;
    
    @FXML
    private Ellipse thugFightEllipse;

    private ShopKeeper weaponShopKeeper;
    private Informant streetInformant;

    
    
    public void initialize() {
        GameStateManager.getInstance().setCurrentLocation("Downtown");
        GameStateManager.getInstance().autoSave();

        if (HUDController.getInstance() != null) {
            HUDController.getInstance().updateHUD();
        }

        // Initialize NPCs
        weaponShopKeeper = new ShopKeeper(
            "Marcus \"Steel\" Rodriguez",
            "Looking for something to even the odds? I've got the best hardware in town.",
            "weapon",
            null);  // Add image path when you have images
        
        streetInformant = new Informant(
            "Whisper",
            "I hear things... things that could be useful to someone looking for revenge.",
            "There's a dangerous thug lurking in the dark alley. Word on the street is he's got the key to the Boss House. If you can take him down, the path to the Mafia's inner circle will be yours.",
            null);// Add image path when you have images
       
        // Add key handlers for ESC, I, and Q
        weaponShopEllipse.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                newScene.setOnKeyPressed(event -> {
                    if (event.getCode() == javafx.scene.input.KeyCode.ESCAPE) {
                        PauseMenuController.openPauseMenu();
                        event.consume();
                        return;
                    }
                    if (event.getCode() == javafx.scene.input.KeyCode.I) {
                        game.MainApp.getInventoryController().open();
                        event.consume();
                    }
                    // Press Q to open Quest Log
                    if (event.getCode() == javafx.scene.input.KeyCode.Q) {
                        game.MainApp.getQuestLogController().toggle();
                        event.consume();
                    }
                });
            }
        });
    }
    
    @FXML
    private void handleWeaponShopHover() {
        weaponShopEllipse.setFill(javafx.scene.paint.Color.web("#ffffff81"));
        weaponShopEllipse.setStroke(javafx.scene.paint.Color.BLACK);
    }
    
    @FXML
    private void handleWeaponShopExit() {
        weaponShopEllipse.setFill(javafx.scene.paint.Color.TRANSPARENT);
        weaponShopEllipse.setStroke(javafx.scene.paint.Color.TRANSPARENT);
    }
    
    @FXML
    private void handleFoodShopHover() {
        foodShopEllipse.setFill(javafx.scene.paint.Color.web("#ffffff81"));
        foodShopEllipse.setStroke(javafx.scene.paint.Color.BLACK);
    }
    
    @FXML
    private void handleFoodShopExit() {
        foodShopEllipse.setFill(javafx.scene.paint.Color.TRANSPARENT);
        foodShopEllipse.setStroke(javafx.scene.paint.Color.TRANSPARENT);
    }


    
    // NPC Interaction Handlers
    @FXML
    private void handleNPC1Clicked() {
        NPCDialogController.openDialog(weaponShopKeeper);
    }
    
    @FXML
    private void handleNPC2Clicked() {
        NPCDialogController.openDialog(streetInformant);
    }
    
    @FXML
    private void handleNPCHover(javafx.scene.input.MouseEvent event) {
        Ellipse ellipse = (Ellipse) event.getSource();
        ellipse.setFill(javafx.scene.paint.Color.web("#ffcc0055"));
        ellipse.setStroke(javafx.scene.paint.Color.GOLD);
    }
    
    @FXML
    private void handleNPCExit(javafx.scene.input.MouseEvent event) {
        Ellipse ellipse = (Ellipse) event.getSource();
        ellipse.setFill(javafx.scene.paint.Color.TRANSPARENT);
        ellipse.setStroke(javafx.scene.paint.Color.TRANSPARENT);
    }
    
    @FXML
    private void openWeaponShop() {
        game.MainApp.getWeaponShopController().open();
    }
    
    @FXML
    private void openFoodShop() {
        game.MainApp.getFoodShopController().open();
    }

    @FXML
    private void openMap() throws Exception {
        GameStateManager.getInstance().setCurrentLocation("Downtown");
        GameStateManager.getInstance().autoSave();
        Parent root = FXMLLoader.load(getClass().getResource("/resources/Map.fxml"));

        Stage stage = (Stage) openMap.getScene().getWindow();
        stage.setScene(new Scene(root));
        stage.setFullScreen(true);
    }
    
    @FXML
    private void startThugFight() throws Exception {
        GameStateManager.getInstance().setCurrentLocation("Downtown_Thug");
        GameStateManager.getInstance().autoSave();
        Parent root = FXMLLoader.load(getClass().getResource("/resources/Fight.fxml"));
        Stage stage = (Stage) thugFightEllipse.getScene().getWindow();
        stage.setScene(new Scene(root));
        stage.setFullScreen(true);
    }
    
    @FXML
    private void handleThugFightHover() {
        thugFightEllipse.setFill(javafx.scene.paint.Color.web("#ff000055"));
        thugFightEllipse.setStroke(javafx.scene.paint.Color.RED);
    }
    
    @FXML
    private void handleThugFightExit() {
        thugFightEllipse.setFill(javafx.scene.paint.Color.TRANSPARENT);
        thugFightEllipse.setStroke(javafx.scene.paint.Color.TRANSPARENT);
    }
}



