package io.github.game2d.dungeoncrawler.entities.Enemies;
import io.github.game2d.dungeoncrawler.entities.Enemy;

public class VenomousFrog {
    public static void applyStats(Enemy enemy) {
        enemy.EnemysetStats("Venomous Frog",
            5, //health
            8, //attack
            1, //defense
            5 //initiative
        );
    }
}
