package io.github.game2d.dungeoncrawler.entities.Enemies;

import io.github.game2d.dungeoncrawler.entities.Enemy;

/**
 * Stat block for the Demon enemy.
 * <p>
 * Stats are health 18, attack 10, defense 2, initiative 5. The name is also used to find the
 * sprite file ({@code demon.png}, see {@code textureKey} in the fight screen).
 */
public class Demon {
    /** Applies the Demon's name and stats to a freshly created {@link Enemy}. */
    public static void applyStats(Enemy enemy) {
        enemy.EnemysetStats("Demon",
            18, //health
            10, //attack
            2, //defense
            5 //initiative
        );
    }
}
