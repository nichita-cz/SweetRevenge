package game.controllers;

import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

public class InputController {

    private InventoryController inventoryController;

    public InputController(InventoryController inventoryController) {
        this.inventoryController = inventoryController;
    }

    public void handleKey(KeyEvent event) {
        if (event.getCode() == KeyCode.I) {
            if (inventoryController.isOpen()) {
                inventoryController.close();
            } else {
                inventoryController.open();
            }
        }
    }
}