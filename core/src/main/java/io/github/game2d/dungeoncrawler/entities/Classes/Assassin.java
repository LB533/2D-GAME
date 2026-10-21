package io.github.game2d.dungeoncrawler.entities.Classes;

import io.github.game2d.dungeoncrawler.entities.Player;
import io.github.game2d.dungeoncrawler.items.Potion;
import io.github.game2d.dungeoncrawler.items.PotionType;
import io.github.game2d.dungeoncrawler.skills.allSkills;

/**
 * Assassin class: high attack and single damage character, starts with the {@code Backstab} skill.
 * <p>
 * Stats are health 24, magick 6, attack 5, defense 2, initiative 6.
 */
public class Assassin {
    public static void applyStats(Player player) {
        player.PlayersetStats("Assassin", 24, 6, 5, 2, 6
        );
    }

    public static void applyPlayerClass(Player player) {

        player.setPlayerClass("Assassin");
        player.addSkill(allSkills.BACKSTAB);
    }


}



