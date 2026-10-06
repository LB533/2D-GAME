package io.github.game2d.dungeoncrawler.entities.Classes;

import io.github.game2d.dungeoncrawler.entities.Player;
import io.github.game2d.dungeoncrawler.items.Potion;
import io.github.game2d.dungeoncrawler.items.PotionType;
import io.github.game2d.dungeoncrawler.skills.allSkills;

public class Assassin {
    public static void applyStats(Player player) {
        player.PlayersetStats("Assassin", 5, 3, 7, 2, 7
        );
    }

    public static void applyPlayerClass(Player player) {

        player.setPlayerClass("Assassin");
        player.addSkill(allSkills.BACKSTAB);
    }


}



