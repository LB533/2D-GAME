package io.github.game2d.dungeoncrawler.entities.Classes;


import io.github.game2d.dungeoncrawler.entities.Player;
import io.github.game2d.dungeoncrawler.items.Potion;


public class Mage {
    public static void applyStats(Player player) {
        player.PlayersetStats("Mage",
            6, // max health
            2,  // attack
            2,  // defense
            2,   // initiative
            10    // magick
        );
    }

    public static void applyPlayerClass(Player player) {
        player.setPlayerClass("Mage");
    }
}
