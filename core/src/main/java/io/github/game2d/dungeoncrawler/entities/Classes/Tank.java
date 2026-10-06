package io.github.game2d.dungeoncrawler.entities.Classes;

import io.github.game2d.dungeoncrawler.entities.Player;
import io.github.game2d.dungeoncrawler.skills.allSkills;

public class Tank {

    public static void applyStats(Player player) {
        player.PlayersetStats("Tank",
            12, 2,5,6,4
        );
    }

    public static void applyPlayerClass(Player player) {

        player.setPlayerClass("Tank");
        player.addSkill(allSkills.SWEEP);
    }
}

