package io.github.game2d.dungeoncrawler.events;

import io.github.game2d.dungeoncrawler.entities.Enemy;
import io.github.game2d.dungeoncrawler.items.Item;
import io.github.game2d.dungeoncrawler.items.ItemMaker;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;


public class BattleDefinition {
    private final String battleId;
    private final List<EnemyMaker> makers;
    private final int goldReward;
    private final ItemMaker itemReward;

    public BattleDefinition(String battleId, int goldReward, ItemMaker itemReward, EnemyMaker... makers) {
        this.battleId = battleId;
        this.goldReward = goldReward;
        this.itemReward = itemReward;
        this.makers = Collections.unmodifiableList(Arrays.asList(makers));
    }


    public List<Enemy> createEnemies() {
        List<Enemy> enemies = new ArrayList<>();
        for (EnemyMaker maker : makers) {
            enemies.add(maker.create());
        }
        return enemies;
    }

    public Item createItemReward() {
        return itemReward == null ? null : itemReward.create();
    }



    public String getbattleId() { return battleId; }
    public int getGoldReward() { return goldReward; }


}
