package io.github.game2d.dungeoncrawler.entities.Classes;


import io.github.game2d.dungeoncrawler.entities.Player;
import io.github.game2d.dungeoncrawler.items.Potion;
import io.github.game2d.dungeoncrawler.skills.allSkills;


public class Mage {
    public static void applyStats(Player player) {
        player.PlayersetStats("Mage", 12, 10, 2, 2, 2
        );
    }

    public static void applyPlayerClass(Player player) {

        player.setPlayerClass("Mage");
        player.addSkill(allSkills.FIREBALL);
    }
}


