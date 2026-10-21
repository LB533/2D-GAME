package io.github.game2d.dungeoncrawler.events;

import io.github.game2d.dungeoncrawler.entities.Enemies.*;
import io.github.game2d.dungeoncrawler.entities.Enemy;
import io.github.game2d.dungeoncrawler.items.All_Items;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

/** Catalog of every {@link BattleDefinition}, looked up by id (for example {@code All_Battles.get("goblin_ambush")}). */
public final class All_Battles {


    public static final EnemyMaker GOBLIN   = maker(Goblin::applyStats);
    public static final EnemyMaker SKELETON = maker(Skeleton::applyStats);
    public static final EnemyMaker DEMON    = maker(Demon::applyStats);
    public static final EnemyMaker VENOMOUS_FROG = maker(VenomousFrog::applyStats);
    public static final EnemyMaker SNAKEMEN = maker(Snakemen::applyStats);
    public static final EnemyMaker MEDUSA = maker(Medusa::applyStats);
    public static final EnemyMaker ICE_GOLEM = maker(IceGolem::applyStats);
    public static final EnemyMaker YETI = maker(Yeti::applyStats);
    public static final EnemyMaker ICE_WYRM = maker(IceWyrm::applyStats);

    private static final Map<String, BattleDefinition> ALL = new HashMap<>();

    static {
        register(new BattleDefinition("goblin_ambush", 10, All_Items::woodenClub, GOBLIN, GOBLIN));
        register(new BattleDefinition("crypt_guards", 15, All_Items::leatherArmor, SKELETON, SKELETON, GOBLIN));
        register(new BattleDefinition("demon_boss", 60,null, DEMON));
        register(new BattleDefinition("swamp_frogs", 20, All_Items::smallHealingPotion, VENOMOUS_FROG, VENOMOUS_FROG));
        register(new BattleDefinition("snake_nest", 25, All_Items::chainmail, SNAKEMEN, SNAKEMEN));
        register(new BattleDefinition("medusa_boss", 100, All_Items::steelAxe, MEDUSA));
        register(new BattleDefinition("frozen_patrol", 25, All_Items::ironShield, ICE_GOLEM, ICE_GOLEM));
        register(new BattleDefinition("yeti_den", 30, All_Items::largeHealingPotion, YETI, ICE_GOLEM));
        register(new BattleDefinition("wyrm_boss", 100, All_Items::plateArmor, ICE_WYRM));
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
