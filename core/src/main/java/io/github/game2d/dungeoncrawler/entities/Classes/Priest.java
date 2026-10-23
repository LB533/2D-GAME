package io.github.game2d.dungeoncrawler.entities.Classes;

import io.github.game2d.dungeoncrawler.entities.Player;
import io.github.game2d.dungeoncrawler.items.Potion;
import io.github.game2d.dungeoncrawler.items.PotionType;
import io.github.game2d.dungeoncrawler.skills.allSkills;

/**
 * Priest class: warrior character with magick capabilities based around healing and buffs, starts with the {@code Regeneration} skill.
 * <p>
 * Stats are health 40, magick 6, attack 3, defense 3, initiative 3.
 */
public class Priest {
    public static void applyStats(Player player) {
        player.PlayersetStats("Priest",
            40, 6, 3,3,3
        );
    }

    public static void applyPlayerClass(Player player) {

        player.setPlayerClass("Priest");
        player.addSkill(allSkills.REGENERATION);
    }
}


