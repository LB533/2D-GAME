package io.github.game2d.dungeoncrawler.entities.Classes;

import io.github.game2d.dungeoncrawler.entities.Player;

public class Tank {

    public static void applyStats(Player player) {
        player.PlayersetStats("Tank",
            12, // max health
            5,  // attack
            6,  // defense
            4,   // initiative
            2    // magick
        );
    }

    public static void applyPlayerClass(Player player) {
        player.setPlayerClass("Tank");
    }


}

