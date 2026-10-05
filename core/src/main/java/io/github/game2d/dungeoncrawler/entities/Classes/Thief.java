package io.github.game2d.dungeoncrawler.entities.Classes;

import io.github.game2d.dungeoncrawler.entities.Player;

public class Thief {
    public static void applyStats(Player player) {
        player.PlayersetStats("Thief",
            5, // max health
            2,  // attack
            3,  // defense
            8,   // initiative
            9    // magick
        );
    }

    public static void applyPlayerClass(Player player) {
        player.setPlayerClass("Thief");
    }

}
