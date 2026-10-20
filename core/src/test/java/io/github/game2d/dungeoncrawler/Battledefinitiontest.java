package io.github.game2d.dungeoncrawler;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import io.github.game2d.dungeoncrawler.entities.Enemy;
import io.github.game2d.dungeoncrawler.events.BattleDefinition;
import io.github.game2d.dungeoncrawler.events.EnemyMaker;
import io.github.game2d.dungeoncrawler.items.All_Items;
import io.github.game2d.dungeoncrawler.items.Item;
import org.junit.jupiter.api.Test;

class Battledefinitiontest {

    private final EnemyMaker maker = new EnemyMaker() {
        @Override
        public Enemy create() {
            return new Enemy(0, 0);
        }
    };

    @Test
    void createsOneEnemyPerMaker() {
        BattleDefinition battle = new BattleDefinition("test", 10, null, maker, maker, maker);

        assertEquals(3, battle.createEnemies().size());
    }

    @Test
    void everyCallBuildsNewEnemies() {
        BattleDefinition battle = new BattleDefinition("test", 10, null, maker);

        List<Enemy> first = battle.createEnemies();
        List<Enemy> second = battle.createEnemies();

        assertNotSame(first.get(0), second.get(0));
    }

    @Test
    void noRewardItemWhenNull() {
        BattleDefinition battle = new BattleDefinition("test", 10, null, maker);

        assertNull(battle.createItemReward());
    }

    @Test
    void rewardItemIsNewEachTime() {
        BattleDefinition battle = new BattleDefinition("test", 10, All_Items::woodenClub, maker);

        Item first = battle.createItemReward();
        Item second = battle.createItemReward();

        assertNotNull(first);
        assertNotSame(first, second);
    }

    @Test
    void keepsTheGoldReward() {
        BattleDefinition battle = new BattleDefinition("test", 25, null, maker);

        assertEquals(25, battle.getGoldReward());
    }
}
