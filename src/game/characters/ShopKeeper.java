package game.characters;

public class ShopKeeper extends NPC {

    private String shopType; // "weapon", "food", etc.

    public ShopKeeper(String name, String dialogue, String shopType, String imagePath) {
        super(name, "Shop Keeper", dialogue, imagePath);
        this.shopType = shopType;
    }

    @Override
    public void interact() {
        System.out.println(getName() + ": " + getDialogue());
    }

    public String getShopType() {
        return shopType;
    }
}
