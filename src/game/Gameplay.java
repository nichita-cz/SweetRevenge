package game;

import game.characters.Trainer;
import game.characters.mainCHaracter;

public class Gameplay {

    private mainCHaracter player;

    public Gameplay(mainCHaracter player) {
        this.player = player;
    }

    // ====== CORE GAMEPLAY ACTIONS ======

    public void goToGym() {
        Trainer t = new Trainer("Rocky", "Gym Trainer",  "“Welcome to the gym! Let’s boost your strength.”", 5, "images/npcs/trainer_rocky.png");

        t.interact();
        playerIncreaseStrength(t.getBoost());
    }



    public void eatFood() {
        System.out.println("You eat some chicken...");
        player.heal(20);
    }

    public void showStats() {
        System.out.println("\n=== PLAYER STATS ===");
        System.out.println("Name: " + player.getName());
        System.out.println("HP: " + player.getHealth());
        System.out.println("Strength: " + player.getStrength());
        System.out.println("====================\n");
    }

    // ====== INTERNAL FUNCTIONS ======

    private void playerIncreaseStrength(int amount) {
        try {
            var field = player.getClass().getDeclaredField("strength");
            field.setAccessible(true);
            int current = (int) field.get(player);
            field.set(player, current + amount);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ====== TEST STARTER ======

    public static void main(String[] args) {

        mainCHaracter p = new mainCHaracter("Nikita", 100, 10, "None");
        Gameplay g = new Gameplay(p);

        g.showStats();
        g.goToGym();
        g.showStats();

        g.showStats();

        g.eatFood();
        g.showStats();
    }
}