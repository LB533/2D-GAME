package io.github.game2d.dungeoncrawler.entities.Classes;

import io.github.game2d.dungeoncrawler.entities.Player;
import io.github.game2d.dungeoncrawler.items.Potion;
import io.github.game2d.dungeoncrawler.items.PotionType;

public class Assassin {
    public static void applyStats(Player player) {
        player.PlayersetStats("Assassin",
            5, // max health
            7,  // attack
            2,  // defense
            7,   // initiative
            3    // magick
        );
    }

    public static void applyPlayerClass(Player player) {
        player.setPlayerClass("Assassin");
    }
}
