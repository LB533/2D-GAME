package io.github.game2d.dungeoncrawler;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import java.util.List;

import io.github.game2d.dungeoncrawler.entities.Enemy;
import io.github.game2d.dungeoncrawler.entities.Player;
import io.github.game2d.dungeoncrawler.events.Battle;
import io.github.game2d.dungeoncrawler.skills.allSkills;
import org.junit.jupiter.api.Test;

class BattleTest {

    private Player player(int health, int magick, int attack, int defense, int initiative) {
        Player p = new Player(0, 0);
        p.PlayersetStats("Hero", health, magick, attack, defense, initiative);
        return p;
    }

    private Enemy enemy(int health, int attack, int defense, int initiative) {
        Enemy e = new Enemy(0, 0);
        e.EnemysetStats("Foe", health, attack, defense, initiative);
        return e;
    }

    // ---------- who goes first ----------

    @Test
    void fasterPlayerGoesFirst() {
        Battle battle = new Battle(player(20, 10, 5, 2, 8), Arrays.asList(enemy(10, 3, 1, 3)));

        assertTrue(battle.isPlayerTurn());
    }

    @Test
    void tieGoesToThePlayer() {
        Battle battle = new Battle(player(20, 10, 5, 2, 4), Arrays.asList(enemy(10, 3, 1, 4)));

        assertTrue(battle.isPlayerTurn());
    }

    @Test
    void fasterEnemyGoesFirst() {
        Battle battle = new Battle(player(20, 10, 5, 2, 1), Arrays.asList(enemy(10, 3, 1, 9)));

        assertFalse(battle.isPlayerTurn());
    }

    @Test
    void deadEnemiesDoNotCountForInitiative() {
        Enemy fast = enemy(10, 3, 1, 9);
        fast.takeDamage(100);
        Battle battle = new Battle(player(20, 10, 5, 2, 1), Arrays.asList(fast, enemy(10, 3, 1, 0)));

        assertTrue(battle.isPlayerTurn());
    }

    // ---------- player attack ----------

    @Test
    void attackDealsAttackMinusDefense() {
        Enemy target = enemy(20, 3, 2, 1);
        Battle battle = new Battle(player(20, 10, 7, 2, 8), Arrays.asList(target));

        int damage = battle.playerAttack(target);

        assertEquals(5, damage);
        assertEquals(15, target.getHealth());
    }

    @Test
    void attackAlwaysDealsAtLeastOne() {
        Enemy target = enemy(20, 3, 50, 1);
        Battle battle = new Battle(player(20, 10, 1, 2, 8), Arrays.asList(target));

        assertEquals(1, battle.playerAttack(target));
    }

    @Test
    void attackEndsThePlayerTurn() {
        Enemy target = enemy(20, 3, 0, 1);
        Battle battle = new Battle(player(20, 10, 2, 2, 8), Arrays.asList(target));

        battle.playerAttack(target);

        assertFalse(battle.isPlayerTurn());
    }

    @Test
    void cannotAttackOutOfTurn() {
        Enemy target = enemy(20, 3, 0, 9);
        Battle battle = new Battle(player(20, 10, 5, 2, 1), Arrays.asList(target));

        assertEquals(0, battle.playerAttack(target));
        assertEquals(20, target.getHealth());
    }

    @Test
    void cannotAttackADeadEnemy() {
        Enemy weak = enemy(1, 1, 0, 1);
        Enemy strong = enemy(50, 1, 0, 1);
        Battle battle = new Battle(player(100, 10, 5, 2, 8), Arrays.asList(weak, strong));
        battle.playerAttack(weak);
        battle.enemyPhase();

        assertEquals(0, battle.playerAttack(weak));
    }

    @Test
    void attackIsLogged() {
        Enemy target = enemy(20, 3, 0, 1);
        Battle battle = new Battle(player(20, 10, 5, 2, 8), Arrays.asList(target));

        battle.playerAttack(target);

        assertFalse(battle.getLog().isEmpty());
        assertTrue(battle.getLog().get(0).startsWith("You hit an enemy for"));
    }

    @Test
    void killingTheLastEnemyWinsTheBattle() {
        Enemy target = enemy(3, 3, 0, 1);
        Battle battle = new Battle(player(20, 10, 5, 2, 8), Arrays.asList(target));

        battle.playerAttack(target);

        assertTrue(battle.isOver());
        assertTrue(battle.playerWon());
        assertTrue(battle.getLog().get(0).contains("defeated"));
    }

    // ---------- skills ----------

    @Test
    void regenerationHealsAndSpendsMagick() {
        Player hero = player(20, 10, 5, 2, 8);
        hero.takeDamage(10);
        Battle battle = new Battle(hero, Arrays.asList(enemy(10, 3, 1, 1)));

        int amount = battle.playerSkill(allSkills.REGENERATION, null);

        assertEquals(5, amount);
        assertEquals(15, hero.getHealth());
        assertEquals(7, hero.getMagick());
        assertFalse(battle.isPlayerTurn());
    }

    @Test
    void backstabHitsOneEnemy() {
        Enemy target = enemy(20, 3, 0, 1);
        Enemy other = enemy(20, 3, 0, 1);
        Battle battle = new Battle(player(20, 10, 5, 2, 8), Arrays.asList(target, other));

        int amount = battle.playerSkill(allSkills.BACKSTAB, target);

        assertEquals(8, amount);
        assertEquals(12, target.getHealth());
        assertEquals(20, other.getHealth());
    }

    @Test
    void backstabNeedsAValidTarget() {
        Enemy inBattle = enemy(20, 3, 0, 1);
        Enemy stranger = enemy(20, 3, 0, 1);
        Battle battle = new Battle(player(20, 10, 5, 2, 8), Arrays.asList(inBattle));

        assertEquals(0, battle.playerSkill(allSkills.BACKSTAB, null));
        assertEquals(0, battle.playerSkill(allSkills.BACKSTAB, stranger));
        assertTrue(battle.isPlayerTurn());
    }

    @Test
    void sweepHitsEveryLivingEnemy() {
        Enemy a = enemy(20, 3, 0, 1);
        Enemy b = enemy(20, 3, 0, 1);
        Enemy dead = enemy(20, 3, 0, 1);
        dead.takeDamage(100);
        Battle battle = new Battle(player(20, 10, 5, 2, 8), Arrays.asList(a, b, dead));

        battle.playerSkill(allSkills.SWEEP, null);

        assertEquals(16, a.getHealth());
        assertEquals(16, b.getHealth());
        assertEquals(0, dead.getHealth());
    }

    @Test
    void skillNeedsEnoughMagick() {
        Player hero = player(20, 2, 5, 2, 8);
        Enemy target = enemy(20, 3, 0, 1);
        Battle battle = new Battle(hero, Arrays.asList(target));

        assertEquals(0, battle.playerSkill(allSkills.FIREBALL, null));
        assertEquals(2, hero.getMagick());
        assertEquals(20, target.getHealth());
        assertTrue(battle.isPlayerTurn());
    }

    @Test
    void cannotUseASkillOutOfTurn() {
        Battle battle = new Battle(player(20, 10, 5, 2, 1), Arrays.asList(enemy(20, 3, 0, 9)));

        assertEquals(0, battle.playerSkill(allSkills.SWEEP, null));
    }

    // ---------- enemy turns ----------

    @Test
    void enemyHitsForAttackMinusDefense() {
        Player hero = player(30, 10, 5, 2, 1);
        Enemy foe = enemy(20, 9, 0, 9);
        Battle battle = new Battle(hero, Arrays.asList(foe));
        int expected = Math.max(1, 9 - hero.getDefense());

        int damage = battle.enemyAct();

        assertEquals(expected, damage);
        assertEquals(30 - expected, hero.getHealth());
    }

    @Test
    void enemiesActOneAtATimeThenTheTurnReturnsToThePlayer() {
        Battle battle = new Battle(player(100, 10, 5, 2, 1),
            Arrays.asList(enemy(20, 5, 0, 9), enemy(20, 5, 0, 9)));

        battle.enemyAct();
        assertFalse(battle.isPlayerTurn());
        assertEquals(0, battle.getLastActor());

        battle.enemyAct();
        assertEquals(1, battle.getLastActor());
        assertTrue(battle.isPlayerTurn());
    }

    @Test
    void enemyActDoesNothingDuringThePlayerTurn() {
        Battle battle = new Battle(player(20, 10, 5, 2, 9), Arrays.asList(enemy(20, 5, 0, 1)));

        assertEquals(0, battle.enemyAct());
    }

    @Test
    void deadEnemiesAreSkipped() {
        Enemy dead = enemy(20, 5, 0, 9);
        dead.takeDamage(100);
        Enemy alive = enemy(20, 5, 0, 9);
        Battle battle = new Battle(player(100, 10, 5, 2, 1), Arrays.asList(dead, alive));

        battle.enemyAct();

        assertEquals(1, battle.getLastActor());
        assertTrue(battle.isPlayerTurn());
    }

    @Test
    void enemyPhaseRunsEveryEnemy() {
        Player hero = player(100, 10, 5, 2, 1);
        List<Enemy> foes = Arrays.asList(enemy(20, 6, 0, 9), enemy(20, 6, 0, 9), enemy(20, 6, 0, 9));
        Battle battle = new Battle(hero, foes);
        int perHit = Math.max(1, 6 - hero.getDefense());

        battle.enemyPhase();

        assertTrue(battle.isPlayerTurn());
        assertEquals(100 - 3 * perHit, hero.getHealth());
        assertEquals(3, battle.getLog().size());
    }

    @Test
    void enemiesCanKillThePlayer() {
        Player hero = player(1, 10, 5, 2, 1);
        Battle battle = new Battle(hero, Arrays.asList(enemy(20, 50, 0, 9)));

        battle.enemyPhase();

        assertTrue(battle.isOver());
        assertFalse(battle.playerWon());
        assertTrue(battle.getLog().get(0).contains("you died"));
    }

    @Test
    void nothingHappensOnceTheBattleIsOver() {
        Enemy target = enemy(1, 3, 0, 1);
        Battle battle = new Battle(player(20, 10, 5, 2, 8), Arrays.asList(target));
        battle.playerAttack(target);

        assertEquals(0, battle.enemyAct());
        assertEquals(0, battle.playerAttack(target));
        assertEquals(0, battle.playerSkill(allSkills.SWEEP, null));
    }
}
