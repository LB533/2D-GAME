package io.github.game2d.dungeoncrawler.entities.Classes;

import io.github.game2d.dungeoncrawler.entities.Player;

/**
 * Thief class: class based around loot and avoiding combat, doesn't start with any skills.
 * <p>
 * Stats are health 24, magick 3, attack 4, defense 3, initiative 8.
 */
public class Thief {
    public static void applyStats(Player player) {
        player.PlayersetStats("Thief",
            24, 3, 4, 3, 8
        );
    }

    public static void applyPlayerClass(Player player) {
        player.setPlayerClass("Thief");
    }


}
