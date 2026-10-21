package io.github.game2d.dungeoncrawler.entities.Classes;


import io.github.game2d.dungeoncrawler.entities.Player;
import io.github.game2d.dungeoncrawler.items.Potion;
import io.github.game2d.dungeoncrawler.skills.allSkills;

/**
 * Mage class: high magick ability, starts with the {@code Fireball} skill.
 * <p>
 * Stats are health 24, magick 1O, attack 2, defense 2, initiative 2.
 */
public class Mage {
    public static void applyStats(Player player) {
        player.PlayersetStats("Mage", 24, 10, 2, 2, 2
        );
    }

    public static void applyPlayerClass(Player player) {

        player.setPlayerClass("Mage");
        player.addSkill(allSkills.FIREBALL);
    }
}


