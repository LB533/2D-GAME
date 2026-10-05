package io.github.game2d.dungeoncrawler.entities.Classes;

import io.github.game2d.dungeoncrawler.entities.Player;
import io.github.game2d.dungeoncrawler.items.Potion;
import io.github.game2d.dungeoncrawler.items.PotionType;

public class Priest {
    public static void applyStats(Player player) {
        player.PlayersetStats("Priest",
            10, // max health
            3,  // attack
            3,  // defense
            3,   // initiative
            5    // magick
        );
    }

    public static void applyPlayerClass(Player player) {
        player.setPlayerClass("Priest");
    }
}
