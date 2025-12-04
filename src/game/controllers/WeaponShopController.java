package game.controllers;

import java.util.ArrayList;
import java.util.List;

import game.characters.mainCHaracter;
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

public class WeaponShopController {

    @FXML private GridPane shopGrid;
    @FXML private Button buyButton;
    @FXML private Button closeButton;
    @FXML private Label playerMoneyLabel;
    
    private Stage shopStage;
    private mainCHaracter player;
    private GameObject selectedItem = null;
    private static final int GRID_COLUMNS = 4; // Items per row
    
    private List<ShopItem> shopInventory = new ArrayList<>();

    public void setPlayer(mainCHaracter player) {
        this.player = player;
        updatePlayerMoneyDisplay();
        initializeShopInventory();
        populateShopGrid();
    }

    @FXML
    private void initialize() {
        // Set up button actions
        buyButton.setOnAction(e -> handleBuyItem());
        closeButton.setOnAction(e -> close());
    }

    // Initialize the shop's inventory with weapons for sale
    private void initializeShopInventory() {
        shopInventory.clear();
        
        // Add weapons with prices
        shopInventory.add(new ShopItem(new Weapon("Brass Knuckles", 15, 0.1), 50));
        shopInventory.add(new ShopItem(new Weapon("Steel Pipe", 25, 0.15), 100));
        shopInventory.add(new ShopItem(new Weapon("Combat Knife", 30, 0.25), 150));
        shopInventory.add(new ShopItem(new Weapon("Baseball Bat", 35, 0.2), 200));
        shopInventory.add(new ShopItem(new Weapon("Chain Whip", 40, 0.3), 300));
        shopInventory.add(new ShopItem(new Weapon("Machete", 50, 0.25), 400));
        shopInventory.add(new ShopItem(new Weapon("Katana", 60, 0.35), 600));
        shopInventory.add(new ShopItem(new Weapon("Legendary Fists", 200, 0.5), 1000));
    }

    // Populate the shop grid with item tiles
    private void populateShopGrid() {
        shopGrid.getChildren().clear();
        
        int row = 0;
        int col = 0;
        
        for (ShopItem shopItem : shopInventory) {
            VBox itemTile = createShopItemTile(shopItem);
            shopGrid.add(itemTile, col, row);
            
            col++;
            if (col >= GRID_COLUMNS) {
                col = 0;
                row++;
            }
        }
    }

    // Create a visual tile for a shop item
    private VBox createShopItemTile(ShopItem shopItem) {
        VBox tile = new VBox(5);
        tile.setAlignment(Pos.CENTER);
        tile.setStyle("-fx-background-color: #333; -fx-border-color: #555; -fx-border-width: 2; -fx-padding: 10; -fx-cursor: hand;");
        tile.setPrefSize(140, 140);
        
        // Item icon
        ImageView icon = new ImageView();
        icon.setFitWidth(70);
        icon.setFitHeight(70);
        icon.setPreserveRatio(true);
        
        try {
            if (shopItem.item.getIconPath() != null && getClass().getResourceAsStream(shopItem.item.getIconPath()) != null) {
                icon.setImage(new Image(getClass().getResourceAsStream(shopItem.item.getIconPath())));
            } else {
                icon.setStyle("-fx-background-color: #555;");
            }
        } catch (Exception e) {
            icon.setStyle("-fx-background-color: #555;");
        }
        
        // Item name
        Label nameLabel = new Label(shopItem.item.getName());
        nameLabel.setStyle("-fx-text-fill: white; -fx-font-size: 12; -fx-font-weight: bold;");
        nameLabel.setMaxWidth(120);
        nameLabel.setWrapText(true);
        nameLabel.setAlignment(Pos.CENTER);
        
        // Price label
        Label priceLabel = new Label("$" + shopItem.price);
        priceLabel.setStyle("-fx-text-fill: #ffd700; -fx-font-size: 11;");
        
        tile.getChildren().addAll(icon, nameLabel, priceLabel);
        
        // Add tooltip with item stats
        Tooltip tooltip = createItemTooltip(shopItem);
        Tooltip.install(tile, tooltip);
        
        // Click handler
        tile.setOnMouseClicked(e -> selectItemTile(tile, shopItem));
        
        return tile;
    }

    // Create tooltip with item details
    private Tooltip createItemTooltip(ShopItem shopItem) {
        StringBuilder tooltipText = new StringBuilder();
        tooltipText.append(shopItem.item.getName()).append("\n");
        tooltipText.append("─────────────────\n");
        
        if (shopItem.item instanceof Weapon) {
            Weapon weapon = (Weapon) shopItem.item;
            tooltipText.append("Type: Weapon\n");
            tooltipText.append("Damage: ").append(weapon.getDamage()).append("\n");
            tooltipText.append("Crit Chance: ").append(String.format("%.0f%%", weapon.getCriticalChance() * 100)).append("\n");
        }
        
        tooltipText.append("─────────────────\n");
        tooltipText.append("Price: $").append(shopItem.price);
        
        Tooltip tooltip = new Tooltip(tooltipText.toString());
        tooltip.setStyle("-fx-background-color: #1a1a1a; -fx-text-fill: #ffa500; -fx-font-size: 12; -fx-padding: 10; -fx-border-color: #ffa500; -fx-border-width: 2;");
        tooltip.setShowDelay(javafx.util.Duration.millis(300));
        
        return tooltip;
    }

    // Handle item tile selection
    private void selectItemTile(VBox tile, ShopItem shopItem) {
        // Reset all tiles
        for (javafx.scene.Node node : shopGrid.getChildren()) {
            if (node instanceof VBox) {
                node.setStyle("-fx-background-color: #333; -fx-border-color: #555; -fx-border-width: 2; -fx-padding: 10; -fx-cursor: hand;");
            }
        }
        
        // Highlight selected tile
        tile.setStyle("-fx-background-color: #1a5c1a; -fx-border-color: #ffa500; -fx-border-width: 3; -fx-padding: 10; -fx-cursor: hand;");
        selectedItem = shopItem.item;
    }

    // Handle buy button
    private void handleBuyItem() {
        if (selectedItem == null) {
            showAlert("No Item Selected", "Please select an item to purchase.");
            return;
        }
        
        // Find the selected shop item with price
        ShopItem shopItem = null;
        for (ShopItem item : shopInventory) {
            if (item.item.equals(selectedItem)) {
                shopItem = item;
                break;
            }
        }
        
        if (shopItem == null) return;
        
        // Check if player has enough money
        game.utils.GameState gameState = game.utils.GameStateManager.getInstance().getGameState();
        int playerMoney = gameState.getMoney();
        if (playerMoney < shopItem.price) {
            showAlert("Insufficient Funds", 
                String.format("You need $%d but only have $%d!", shopItem.price, playerMoney));
            return;
        }
        
        // Process purchase
        gameState.setMoney(playerMoney - shopItem.price);
        player.addToInventory(selectedItem);
        game.utils.QuestManager questManager = game.utils.GameStateManager.getInstance()
            .getGameState()
            .getQuestManager();
        questManager.completeQuestByName(game.utils.QuestManager.QUEST_BUY_WEAPON);
        
        updatePlayerMoneyDisplay();
        selectedItem = null;
        
        // Save game and update HUD
        game.utils.GameStateManager.getInstance().autoSave();
        if (HUDController.getInstance() != null) {
            HUDController.getInstance().updateHUD();
        }
    }

    // Update the player's money display
    private void updatePlayerMoneyDisplay() {
        int money = game.utils.GameStateManager.getInstance().getGameState().getMoney();
        playerMoneyLabel.setText("$" + money);
    }

    // Show alert dialog
    private void showAlert(String title, String content) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        ((javafx.stage.Stage)alert.getDialogPane().getScene().getWindow()).setAlwaysOnTop(true);
        alert.showAndWait();
    }

    public void open() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/resources/WeaponShop.fxml"));
            javafx.scene.Parent root = loader.load();

            WeaponShopController controller = loader.getController();
            controller.setPlayer(game.utils.GameStateManager.getInstance().getCharacter());

            shopStage = new Stage();
            if (game.MainApp.getPrimaryStage() != null) {
                shopStage.initOwner(game.MainApp.getPrimaryStage());
            }
            shopStage.setAlwaysOnTop(true);
            shopStage.initModality(javafx.stage.Modality.APPLICATION_MODAL);
            javafx.scene.Scene scene = new javafx.scene.Scene(root);
            
            controller.shopStage = shopStage;
            
            shopStage.setScene(scene);
            shopStage.setTitle("Weapon Shop");
            shopStage.setResizable(false);
            shopStage.showAndWait();
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void close() {
        if (shopStage != null) {
            shopStage.close();
            shopStage = null;
        }
    }

    // Inner class to represent items in the shop with prices
    private static class ShopItem {
        GameObject item;
        int price;
        
        ShopItem(GameObject item, int price) {
            this.item = item;
            this.price = price;
        }
    }
}
