package io.github.game2d.dungeoncrawler.entities.Enemies;

import io.github.game2d.dungeoncrawler.entities.Enemy;

public class Demon {
    public static void applyStats(Enemy enemy) {
        enemy.EnemysetStats("Demon",
            18, //health
            8, //attack
            2, //defense
            5 //initiative
        );
    }
}
