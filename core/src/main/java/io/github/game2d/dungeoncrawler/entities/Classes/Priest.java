package io.github.game2d.dungeoncrawler.entities.Classes;

import io.github.game2d.dungeoncrawler.entities.Player;
import io.github.game2d.dungeoncrawler.items.Potion;
import io.github.game2d.dungeoncrawler.items.PotionType;
import io.github.game2d.dungeoncrawler.skills.allSkills;

public class Priest {
    public static void applyStats(Player player) {
        player.PlayersetStats("Priest",
            20, 6, 3,3,3
        );
    }

    public static void applyPlayerClass(Player player) {

        player.setPlayerClass("Priest");
        player.addSkill(allSkills.REGENERATION);
    }
}


