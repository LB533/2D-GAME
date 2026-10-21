package io.github.game2d.dungeoncrawler.entities.Classes;

import io.github.game2d.dungeoncrawler.entities.Player;
import io.github.game2d.dungeoncrawler.skills.allSkills;

/**
 * Tank class: high health and defense, starts with the {@code Sweep} skill.
 * <p>
 * Stats are health 48, magick 6, attack 5, defense 4, initiative 4.
 */
public class Tank {

    /** Sets the Tank's name and base stats on the player. */
    public static void applyStats(Player player) {
        player.PlayersetStats("Tank",
            48, 6,5,4,4
        );
    }

    /** Marks the player as a Tank and teaches the starting skill. */
    public static void applyPlayerClass(Player player) {

        player.setPlayerClass("Tank");
        player.addSkill(allSkills.SWEEP);
    }
}

