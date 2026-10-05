package io.github.game2d.dungeoncrawler.entities.Enemies;

import io.github.game2d.dungeoncrawler.entities.Enemy;

public class Demon {
    public static void applyStats(Enemy enemy) {
        enemy.EnemysetStats("Demon",
            7, //health
            5, //attack
            3, //defense
            5 //initiative
        );
    }
}
