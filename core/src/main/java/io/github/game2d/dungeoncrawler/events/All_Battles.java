package io.github.game2d.dungeoncrawler.events;

import io.github.game2d.dungeoncrawler.entities.Enemies.Demon;
import io.github.game2d.dungeoncrawler.entities.Enemies.Goblin;
import io.github.game2d.dungeoncrawler.entities.Enemies.Skeleton;
import io.github.game2d.dungeoncrawler.entities.Enemy;
import io.github.game2d.dungeoncrawler.items.All_Items;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;


public final class All_Battles {


    public static final EnemyMaker GOBLIN   = maker(Goblin::applyStats);
    public static final EnemyMaker SKELETON = maker(Skeleton::applyStats);
    public static final EnemyMaker DEMON    = maker(Demon::applyStats);

    private static final Map<String, BattleDefinition> ALL = new HashMap<>();

    static {
        register(new BattleDefinition("goblin_ambush", 10, All_Items::woodenClub, GOBLIN, GOBLIN));
        register(new BattleDefinition("crypt_guards", 15, All_Items::leatherArmor, SKELETON, SKELETON, GOBLIN));
        register(new BattleDefinition("demon_boss", 60,null, DEMON));
    }

    private All_Battles() { }


    private static EnemyMaker maker(final Consumer<Enemy> stats) {
        return new EnemyMaker() {
            @Override
            public Enemy create() {
                Enemy enemy = new Enemy(0, 0);
                stats.accept(enemy);
                return enemy;
            }
        };
    }

    private static void register(BattleDefinition definition) {
        if (ALL.containsKey(definition.getbattleId())) {
            throw new IllegalStateException("Duplicate battle id: " + definition.getbattleId());
        }
        ALL.put(definition.getbattleId(), definition);
    }


    public static BattleDefinition get(String id) {
        BattleDefinition definition = ALL.get(id);
        if (definition == null) {
            throw new IllegalArgumentException("Unknown battle id: '" + id + "'");
        }
        return definition;
    }
}
