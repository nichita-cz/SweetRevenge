package game.controllers;
import game.characters.mainCHaracter;
import game.objects.Food;
import game.objects.GameObject;
import game.objects.Weapon;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class InventoryController {

    
    @FXML private GridPane inventoryGrid;
    @FXML private Button useButton;
    @FXML private Button dropButton;
    @FXML private Button closeButton;
    @FXML private Label equippedWeaponLabel;
    private Stage inventoryStage;
    private boolean isOpen = false;

    private mainCHaracter player;
    private GameObject selectedItem = null;
    private static final int GRID_COLUMNS = 5; // Items per row

    public void setPlayer(mainCHaracter player) {
        this.player = player;
        populateInventoryGrid();
    }

    @FXML
    private void initialize() {
        // Set up button actions
        useButton.setOnAction(e -> handleUseEquip());
        dropButton.setOnAction(e -> handleDrop());
        closeButton.setOnAction(e -> close());
    }

    
    public InventoryController() {
        
    }
    
    // Populate the inventory grid with item tiles
    private void populateInventoryGrid() {
        inventoryGrid.getChildren().clear();
        
        int row = 0;
        int col = 0;
        
        for (GameObject item : player.getInventory()) {
            VBox itemTile = createItemTile(item);
            inventoryGrid.add(itemTile, col, row);
            
            col++;
            if (col >= GRID_COLUMNS) {
                col = 0;
                row++;
            }
        }
    }
    
    // Create a visual tile for an item
    private VBox createItemTile(GameObject item) {
        VBox tile = new VBox(5);
        tile.setAlignment(Pos.CENTER);
        tile.setStyle("-fx-background-color: #333; -fx-border-color: #555; -fx-border-width: 2; -fx-padding: 10; -fx-cursor: hand;");
        tile.setPrefSize(100, 100);
        
        // Item icon
        ImageView icon = new ImageView();
        icon.setFitWidth(60);
        icon.setFitHeight(60);
        icon.setPreserveRatio(true);
        
        try {
            if (item.getIconPath() != null && getClass().getResourceAsStream(item.getIconPath()) != null) {
                icon.setImage(new Image(getClass().getResourceAsStream(item.getIconPath())));
            } else {
                // Create a simple colored rectangle as placeholder
                icon.setStyle("-fx-background-color: #555;");
            }
        } catch (Exception e) {
            // If image fails, just use a placeholder
            icon.setStyle("-fx-background-color: #555;");
        }
        
        // Item name
        Label nameLabel = new Label(item.getName());
        nameLabel.setStyle("-fx-text-fill: white; -fx-font-size: 10;");
        nameLabel.setMaxWidth(90);
        nameLabel.setWrapText(true);
        nameLabel.setAlignment(Pos.CENTER);
        
        tile.getChildren().addAll(icon, nameLabel);
        
        // Add tooltip with item stats
        Tooltip tooltip = createItemTooltip(item);
        Tooltip.install(tile, tooltip);
        
        // Click handler
        tile.setOnMouseClicked(e -> selectItemTile(tile, item));
        
        return tile;
    }
    
    // Create tooltip with item details
    private Tooltip createItemTooltip(GameObject item) {
        StringBuilder tooltipText = new StringBuilder();
        tooltipText.append(item.getName()).append("\n");
        tooltipText.append("─────────────────\n");
        
        if (item instanceof Weapon) {
            Weapon weapon = (Weapon) item;
            tooltipText.append("Type: Weapon\n");
            tooltipText.append("Damage: ").append(weapon.getDamage()).append("\n");
            tooltipText.append("Crit Chance: ").append(String.format("%.0f%%", weapon.getCriticalChance() * 100));
        } else if (item instanceof Food) {
            Food food = (Food) item;
            tooltipText.append("Type: Food\n");
            tooltipText.append("Health Restore: +").append(food.getHealthRestore()).append("\n");
            tooltipText.append("Power Boost: +").append(food.getPowerBoost());
        } else {
            tooltipText.append("Type: Item");
        }
        
        Tooltip tooltip = new Tooltip(tooltipText.toString());
        tooltip.setStyle("-fx-background-color: #1a1a1a; -fx-text-fill: #ffa500; -fx-font-size: 12; -fx-padding: 10; -fx-border-color: #ffa500; -fx-border-width: 2;");
        tooltip.setShowDelay(javafx.util.Duration.millis(300));
        
        return tooltip;
    }
    
    // Handle item tile selection
    private void selectItemTile(VBox tile, GameObject item) {
        // Reset all tiles
        for (javafx.scene.Node node : inventoryGrid.getChildren()) {
            if (node instanceof VBox) {
                node.setStyle("-fx-background-color: #333; -fx-border-color: #555; -fx-border-width: 2; -fx-padding: 10; -fx-cursor: hand;");
            }
        }
        
        // Highlight selected tile
        tile.setStyle("-fx-background-color: #1a5c1a; -fx-border-color: #ffa500; -fx-border-width: 3; -fx-padding: 10; -fx-cursor: hand;");
        selectedItem = item;
    }
    
    // Handle use/equip button
    private void handleUseEquip() {
        if (selectedItem == null) {
            showAlert("No Item Selected", "Please select an item to use or equip.");
            return;
        }
        
        if (selectedItem instanceof Weapon) {
            equipWeapon((Weapon) selectedItem);
        } else if (selectedItem instanceof Food) {
            eatFood((Food) selectedItem);
        }
    }
    
    // Equip a weapon
    private void equipWeapon(Weapon weapon) {
        Weapon currentWeapon = player.getEquippedWeapon();
        
        if (currentWeapon != null && currentWeapon.equals(weapon)) {
            // Already equipped, do nothing
            return;
        }
        
        player.setEquippedWeapon(weapon);
        updateEquippedWeaponDisplay();
        populateInventoryGrid();
        selectedItem = null;
        
        // Save and update HUD
        game.utils.GameStateManager.getInstance().autoSave();
        if (HUDController.getInstance() != null) {
            HUDController.getInstance().updateHUD();        
        }
    }
    
    // Eat food to restore health/boost stats
    private void eatFood(Food food) {
        // Restore health
        int currentHealth = player.getHealth();
        int maxHealth = getMaxHealthForClass(player.getPower());
        int newHealth = Math.min(currentHealth + food.getHealthRestore(), maxHealth);
        player.setHealth(newHealth);
        
        // Boost strength
        player.setStrength(player.getStrength() + food.getPowerBoost());
        
        showAlert("Food Consumed", 
            String.format("Ate %s!\nHealth: +%d (now %d/%d)\nStrength: +%d (now %d)", 
                food.getName(), food.getHealthRestore(), newHealth, maxHealth, 
                food.getPowerBoost(), player.getStrength()));
        
        // Remove food from inventory
        player.removeItem(food);
        populateInventoryGrid();
        selectedItem = null;
        
        // Save and update HUD
        game.utils.GameStateManager.getInstance().autoSave();
        if (HUDController.getInstance() != null) {
            HUDController.getInstance().updateHUD();
        }
    }
    
    // Handle drop button
    private void handleDrop() {
        if (selectedItem == null) {
            showAlert("No Item Selected", "Please select an item to drop.");
            return;
        }
        
        // If dropping equipped weapon, unequip it first
        if (selectedItem instanceof Weapon && selectedItem.equals(player.getEquippedWeapon())) {
            player.setEquippedWeapon(null);
            updateEquippedWeaponDisplay();
        }
        
        player.removeItem(selectedItem);
        populateInventoryGrid();
        selectedItem = null;
        showAlert("Item Dropped", "Dropped " + selectedItem.getName());
        
        game.utils.GameStateManager.getInstance().autoSave();
    }
    
    // Update equipped weapon label
    private void updateEquippedWeaponDisplay() {
        Weapon equipped = player.getEquippedWeapon();
        if (equipped != null) {
            equippedWeaponLabel.setText(String.format("%s (DMG: %d)", 
                equipped.getName(), equipped.getDamage()));
        } else {
            equippedWeaponLabel.setText("None");
        }
    }
    
    // Get max health for class
    private int getMaxHealthForClass(String characterClass) {
        if (characterClass == null) return 100;
        
        switch (characterClass.toLowerCase()) {
            case "boxer": return 100;
            case "assassin": return 80;
            case "street fighter": return 90;
            case "warrior": return 120;
            case "brawler": return 110;
            default: return 100;
        }
    }
    
    // Show alert dialog
    private void showAlert(String title, String content) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
            if (inventoryStage != null) {
        alert.initOwner(inventoryStage);
    }

        alert.showAndWait();
    }

    public void open(){
    
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/resources/InventoryWindow.fxml"));
            javafx.scene.Parent root = loader.load();

            InventoryController controller = loader.getController();
            controller.setPlayer(game.utils.GameStateManager.getInstance().getCharacter());

            inventoryStage = new Stage();
            if (game.MainApp.getPrimaryStage() != null) {
                inventoryStage.initOwner(game.MainApp.getPrimaryStage());
            }
            inventoryStage.setAlwaysOnTop(true);
            inventoryStage.initModality(javafx.stage.Modality.APPLICATION_MODAL);
            javafx.scene.Scene scene = new javafx.scene.Scene(root);
            
            // Give the stage reference to the FXML controller
            controller.inventoryStage = inventoryStage;
            controller.isOpen = true;
            
            // Add event filter to intercept I key to close inventory
            scene.addEventFilter(javafx.scene.input.KeyEvent.KEY_PRESSED, event -> {
                if (event.getCode() == javafx.scene.input.KeyCode.I) {
                    controller.close();
                    event.consume();
                }
            });
            
            inventoryStage.setScene(scene);
            inventoryStage.setTitle("Inventory");
            inventoryStage.setResizable(false);
            inventoryStage.showAndWait();
            isOpen = false;
            
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        

    }
    
    public void close(){

        if(inventoryStage != null){
            inventoryStage.close();
            inventoryStage = null;
            isOpen = false;
        }

    }

    public boolean isOpen() {
        return isOpen;
    }

}
