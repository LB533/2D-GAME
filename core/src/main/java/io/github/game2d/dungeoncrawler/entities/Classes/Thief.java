package io.github.game2d.dungeoncrawler.entities.Classes;

import io.github.game2d.dungeoncrawler.entities.Player;

public class Thief {
    public static void applyStats(Player player) {
        player.PlayersetStats("Thief",
            12, 3, 4, 3, 8
        );
    }

    public static void applyPlayerClass(Player player) {
        player.setPlayerClass("Thief");
    }


}
