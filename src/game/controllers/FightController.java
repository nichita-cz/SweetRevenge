package game.controllers;

import game.characters.Enemy;
import game.characters.mainCHaracter;
import game.objects.Food;
import game.utils.GameStateManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;

public class FightController {

    @FXML
    private Label playerNameLabel;
    
    @FXML
    private Label playerHealthLabel;
    
    @FXML
    private ProgressBar playerHealthBar;
    
    @FXML
    private Label playerPowerLabel;
    
    @FXML
    private Label playerWeaponLabel;
    
    @FXML
    private Label enemyNameLabel;
    
    @FXML
    private Label enemyHealthLabel;
    
    @FXML
    private ProgressBar enemyHealthBar;
    
    @FXML
    private Label enemyPowerLabel;
    
    @FXML
    private Label roundLabel;
    
    @FXML
    private ScrollPane battleLogScrollPane;
    
    @FXML
    private VBox battleLogBox;
    
    @FXML
    private Button attackButton;
    
    @FXML
    private Button defendButton;
    
    @FXML
    private Button useItemButton;
    
    @FXML
    private Button fleeButton;
    
    @FXML
    private Rectangle playerHealthBarRect;
    
    private mainCHaracter player;
    private Enemy enemy;
    private int currentRound = 1;
    private boolean playerDefending = false;
    private String previousLocation = "Map"; // Track where player came from
    private boolean isBossFight = false;
    
    public void initialize() {
        // Get player from game state
        player = GameStateManager.getInstance().getCharacter();
        
        // Determine enemy based on previous location
        String location = GameStateManager.getInstance().getCurrentLocation();
        
        if ("MafiaHouse".equals(location)) {
            // Boss fight
            enemy = new Enemy("Don Moretti - Mafia Boss", 150, 50);
            isBossFight = true;
            previousLocation = "MafiaHouse";
        } else if ("BossHouse_Guard".equals(location)) {
            // Mafia Guard fight
            enemy = new Enemy("Mafia Guard", 120, 25);
            isBossFight = false;
            previousLocation = "BossHouse";
            addBattleLog("Guard: You'll have to get through me to reach the Mafia Boss!");
        } else if ("Downtown_Thug".equals(location)) {
            // Street Thug fight
            enemy = new Enemy("Street Thug", 80, 18);
            isBossFight = false;
            previousLocation = "Downtown";
        } else {
            // Default fight
            enemy = new Enemy("Street Thug", 80, 30);
            isBossFight = false;
            previousLocation = location;
        }
        
        // Initialize UI
        updatePlayerUI();
        updateEnemyUI();
        updateRound();
        
        addBattleLog("Fight started! " + player.getName() + " vs " + enemy.getName());
    }
    
    private void updatePlayerUI() {
        playerNameLabel.setText(player.getName());
        playerHealthLabel.setText(player.getHealth() + "");
        playerHealthBar.setProgress((double) player.getHealth() / 100.0);
        playerPowerLabel.setText(String.valueOf(player.getPower()));
        
        if (player.getEquippedWeapon() != null) {
            playerWeaponLabel.setText(player.getEquippedWeapon().getName());
        } else {
            playerWeaponLabel.setText("Bare Fists");
        }
        
        // Update health bar rectangle width
        playerHealthBarRect.setWidth(1520 * ((double) player.getHealth() / 100.0));
    }
    
    private void updateEnemyUI() {
        enemyNameLabel.setText(enemy.getName());
        enemyHealthLabel.setText(enemy.getHealth() + "");
        enemyHealthBar.setProgress((double) enemy.getHealth() / enemy.getMaxHealth());
        enemyPowerLabel.setText(String.valueOf(enemy.attackPower()));
    }
    
    private void updateRound() {
        roundLabel.setText("Round " + currentRound);
    }
    
    private void addBattleLog(String message) {
        Label logEntry = new Label(message);
        logEntry.setStyle("-fx-text-fill: white; -fx-font-size: 14px; -fx-padding: 2;");
        battleLogBox.getChildren().add(logEntry);
        
        // Auto-scroll to bottom
        battleLogScrollPane.setVvalue(1.0);
    }
    
    @FXML
    private void handleAttack() {
        if (checkBattleEnd()) return;
        
        playerDefending = false;
        
        // Player attacks
        int damage = calculateDamage(player.getStrength(), player.getEquippedWeapon() != null ? player.getEquippedWeapon().getDamage() : 0);
        enemy.takeDamage(damage);
        addBattleLog("You attack for " + damage + " damage!");
        updateEnemyUI();
        
        if (checkBattleEnd()) return;
        
        // Enemy counter-attacks
        enemyTurn();
        
        currentRound++;
        updateRound();
    }
    
    @FXML
    private void handleDefend() {
        if (checkBattleEnd()) return;
        
        playerDefending = true;
        addBattleLog("You take a defensive stance!");
        
        // Enemy attacks but damage is reduced
        enemyTurn();
        
        currentRound++;
        updateRound();
    }
    
    @FXML
    private void handleUseItem() {
        if (checkBattleEnd()) return;
        
        // Open inventory to select food item
        // For now, just use the first food item found
        for (var item : player.getInventory()) {
            if (item instanceof Food) {
                Food food = (Food) item;
                player.setHealth(Math.min(100, player.getHealth() + food.getHealthRestore()));
                player.setStrength(player.getStrength() + food.getPowerBoost());
                player.removeItem(food);
                addBattleLog("Used " + food.getName() + "! Restored health and gained power!");
                updatePlayerUI();
                
                // Enemy gets a turn
                enemyTurn();
                
                currentRound++;
                updateRound();
                return;
            }
        }
        
        addBattleLog("No usable items in inventory!");
    }
    
    @FXML
    private void handleFlee() {
        addBattleLog("You fled from battle!");
        
        try {
            // Return to previous location
            Parent root = FXMLLoader.load(getClass().getResource("/resources/Map.fxml"));
            Stage stage = (Stage) fleeButton.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setFullScreen(true);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void enemyTurn() {
        int damage = enemy.attackPower();
        
        if (playerDefending) {
            damage = damage / 2;
            addBattleLog(enemy.getName() + " attacks for " + damage + " damage (reduced by defense)!");
        } else {
            addBattleLog(enemy.getName() + " attacks for " + damage + " damage!");
        }
        
        player.setHealth(player.getHealth() - damage);
        updatePlayerUI();
        checkBattleEnd();
    }
    
    private int calculateDamage(int basePower, int weaponDamage) {
        return basePower + weaponDamage + (int)(Math.random() * 10);
    }
    
    private boolean checkBattleEnd() {
        if (enemy.getHealth() <= 0) {
            disableButtons();
            
            if (isBossFight) {
                // Boss defeated - game won!
                addBattleLog("CONGRATULATIONS! FIGHT WON!");
                addBattleLog("YOU HAVE DEFEATED THE MAFIA BOSS!");
                addBattleLog("GAME WON! Sweet Revenge is complete!");
                
                // Show victory screen after 3 seconds
                javafx.animation.PauseTransition pause = new javafx.animation.PauseTransition(javafx.util.Duration.seconds(3));
                pause.setOnFinished(event -> {
                    try {
                        // Show victory alert
                        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION);
                        alert.setTitle("GAME WON!");
                        alert.setHeaderText("CONGRATULATIONS!");
                        alert.setContentText("You have completed your Sweet Revenge! The Mafia Boss has been defeated!");
                        javafx.stage.Stage alertStage = (javafx.stage.Stage) alert.getDialogPane().getScene().getWindow();
                        alertStage.setAlwaysOnTop(true);
                        alert.showAndWait();
                        
                        // Return to main menu
                        Parent root = FXMLLoader.load(getClass().getResource("/resources/MainMenu.fxml"));
                        Stage stage = (Stage) attackButton.getScene().getWindow();
                        stage.setScene(new Scene(root));
                        stage.setFullScreen(false);
                        stage.centerOnScreen();
                    } catch (Exception e) {
                        e.printStackTrace();
                        // If alert fails, still go to main menu
                        try {
                            Parent root = FXMLLoader.load(getClass().getResource("/resources/MainMenu.fxml"));
                            Stage stage = (Stage) attackButton.getScene().getWindow();
                            stage.setScene(new Scene(root));
                            stage.setFullScreen(false);
                            stage.centerOnScreen();
                        } catch (Exception ex) {
                            ex.printStackTrace();
                        }
                    }
                });
                pause.play();
            } else {
                // Regular fight won
                addBattleLog("CONGRATULATIONS! FIGHT WON!");
                addBattleLog("You defeated " + enemy.getName() + "!");
                
                // If thug fight, unlock boss house
                if ("Downtown_Thug".equals(GameStateManager.getInstance().getCurrentLocation())) {
                    addBattleLog("You found the Boss House key!");
                    game.utils.QuestManager qm = GameStateManager.getInstance().getGameState().getQuestManager();
                    qm.completeQuestByName(game.utils.QuestManager.QUEST_THUG_KEY);
                    GameStateManager.getInstance().autoSave();
                    System.out.println("Thug defeated - Boss House unlocked!");
                }
                
                // If guard fight, unlock mafia house
                if ("BossHouse_Guard".equals(GameStateManager.getInstance().getCurrentLocation())) {
                    addBattleLog("The path to the Mafia Boss is now open!");
                    game.utils.QuestManager qm = GameStateManager.getInstance().getGameState().getQuestManager();
                    qm.completeQuestByName(game.utils.QuestManager.QUEST_GUARD_DEFEATED);
                    GameStateManager.getInstance().autoSave();
                    System.out.println("Guard defeated - Mafia House unlocked!");
                }
                
                addBattleLog("Returning to previous location...");
                
                // Return to previous location after 5 seconds
                javafx.animation.PauseTransition pause = new javafx.animation.PauseTransition(javafx.util.Duration.seconds(5));
                pause.setOnFinished(event -> {
                    try {
                        String fxmlPath = "/resources/" + previousLocation + ".fxml";
                        Parent root = FXMLLoader.load(getClass().getResource(fxmlPath));
                        Stage stage = (Stage) attackButton.getScene().getWindow();
                        stage.setScene(new Scene(root));
                        stage.setFullScreen(true);
                    } catch (Exception e) {
                        // If loading previous location fails, go to Map
                        try {
                            Parent root = FXMLLoader.load(getClass().getResource("/resources/Map.fxml"));
                            Stage stage = (Stage) attackButton.getScene().getWindow();
                            stage.setScene(new Scene(root));
                            stage.setFullScreen(true);
                        } catch (Exception ex) {
                            ex.printStackTrace();
                        }
                    }
                });
                pause.play();
            }
            
            return true;
        }
        
        if (player.getHealth() <= 0) {
            addBattleLog("DEFEAT! You were defeated by " + enemy.getName() + "!");
            disableButtons();

            addBattleLog("You have been defeated.");
            addBattleLog("Train more and come back stronger!");
            addBattleLog("Returning to Map...");

            
            // Game over or return to map
            javafx.animation.PauseTransition pause = new javafx.animation.PauseTransition(javafx.util.Duration.seconds(3));
            pause.setOnFinished(event -> {
                try {
                    player.setHealth(50); // Restore some health
                    GameStateManager.getInstance().autoSave();
                    Parent root = FXMLLoader.load(getClass().getResource("/resources/Map.fxml"));
                    Stage stage = (Stage) attackButton.getScene().getWindow();
                    stage.setScene(new Scene(root));
                    stage.setFullScreen(true);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
            pause.play();
            
            return true;
        }
        
        return false;
    }
    
    private void disableButtons() {
        attackButton.setDisable(true);
        defendButton.setDisable(true);
        useItemButton.setDisable(true);
        fleeButton.setDisable(true);
    }
}
