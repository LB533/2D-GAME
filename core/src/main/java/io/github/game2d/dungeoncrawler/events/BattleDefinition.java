package io.github.game2d.dungeoncrawler.events;

import io.github.game2d.dungeoncrawler.entities.Enemy;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;


public class BattleDefinition {
    private final String id;
    private final List<EnemyMaker> makers;
    private final int goldReward;

    public BattleDefinition(String id, int goldReward, EnemyMaker... makers) {
        this.id = id;
        this.goldReward = goldReward;
        this.makers = Collections.unmodifiableList(Arrays.asList(makers));
    }


    public List<Enemy> createEnemies() {
        List<Enemy> enemies = new ArrayList<>();
        for (EnemyMaker maker : makers) {
            enemies.add(maker.create());
        }
        return enemies;
    }

    public String getId() { return id; }
    public int getGoldReward() { return goldReward; }

}
