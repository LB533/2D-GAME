package io.github.game2d.dungeoncrawler;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

import io.github.game2d.dungeoncrawler.entities.Enemies.Demon;
import io.github.game2d.dungeoncrawler.entities.Enemies.Goblin;
import io.github.game2d.dungeoncrawler.entities.Enemies.IceGolem;
import io.github.game2d.dungeoncrawler.entities.Enemies.IceWyrm;
import io.github.game2d.dungeoncrawler.entities.Enemies.Medusa;
import io.github.game2d.dungeoncrawler.entities.Enemies.Skeleton;
import io.github.game2d.dungeoncrawler.entities.Enemies.Snakemen;
import io.github.game2d.dungeoncrawler.entities.Enemies.VenomousFrog;
import io.github.game2d.dungeoncrawler.entities.Enemies.Yeti;
import io.github.game2d.dungeoncrawler.entities.Enemy;
import io.github.game2d.dungeoncrawler.entities.Player;
import io.github.game2d.dungeoncrawler.events.Event;
import io.github.game2d.dungeoncrawler.events.choices.Choice;
import io.github.game2d.dungeoncrawler.events.requirement.IsClass;
import io.github.game2d.dungeoncrawler.skills.allSkills;
import io.github.game2d.dungeoncrawler.skills.skill;
import io.github.game2d.dungeoncrawler.skills.skillType;
import org.junit.jupiter.api.Test;

class SkillsEnemiesAndEventsTest {

    // ---------- enemy ----------

    @Test
    void enemyTakesDamage() {
        Enemy e = new Enemy(0, 0);
        e.EnemysetStats("Foe", 10, 3, 1, 2);

        e.takeDamage(4);

        assertEquals(6, e.getHealth());
        assertTrue(e.isAlive());
    }

    @Test
    void enemyHealthNeverGoesBelowZero() {
        Enemy e = new Enemy(0, 0);
        e.EnemysetStats("Foe", 10, 3, 1, 2);

        e.takeDamage(999);

        assertEquals(0, e.getHealth());
        assertFalse(e.isAlive());
    }

    @Test
    void enemyKeepsItsStats() {
        Enemy e = new Enemy(0, 0);
        e.EnemysetStats("Foe", 10, 3, 1, 2);

        assertEquals("Foe", e.getName());
        assertEquals(3, e.getAttack());
        assertEquals(1, e.getDefense());
        assertEquals(2, e.getInitiative());
    }

    private Enemy build(String expectedName, java.util.function.Consumer<Enemy> stats) {
        Enemy e = new Enemy(0, 0);
        stats.accept(e);
        assertEquals(expectedName, e.getName());
        return e;
    }

    @Test
    void everyEnemyTypeHasSaneStats() {
        List<Enemy> all = new ArrayList<>();
        all.add(build("Demon", Demon::applyStats));
        all.add(build("Goblin", Goblin::applyStats));
        all.add(build("Ice Golem", IceGolem::applyStats));
        all.add(build("Ice Wyrm", IceWyrm::applyStats));
        all.add(build("Medusa", Medusa::applyStats));
        all.add(build("Skeleton", Skeleton::applyStats));
        all.add(build("Snakemen", Snakemen::applyStats));
        all.add(build("Venomous Frog", VenomousFrog::applyStats));
        all.add(build("Yeti", Yeti::applyStats));

        for (Enemy e : all) {
            assertTrue(e.getHealth() > 0, e.getName() + " health");
            assertTrue(e.getAttack() > 0, e.getName() + " attack");
            assertTrue(e.getDefense() >= 0, e.getName() + " defense");
            assertTrue(e.getInitiative() >= 0, e.getName() + " initiative");
        }
    }

    // ---------- skills ----------

    @Test
    void skillKeepsItsValues() {
        skill s = new skill("Zap", 2, "Zaps.", 6, skillType.ENEMY);

        assertEquals("Zap", s.getName());
        assertEquals(2, s.getCost());
        assertEquals("Zaps.", s.getDescription());
        assertEquals(6, s.getAmount());
        assertEquals(skillType.ENEMY, s.getType());
    }

    @Test
    void skillCatalogTypes() {
        assertEquals(skillType.ALL_ENEMY, allSkills.FIREBALL.getType());
        assertEquals(skillType.ALL_ENEMY, allSkills.SWEEP.getType());
        assertEquals(skillType.ENEMY, allSkills.BACKSTAB.getType());
        assertEquals(skillType.SELF, allSkills.REGENERATION.getType());
    }

    @Test
    void everyCatalogSkillIsUsable() {
        skill[] all = { allSkills.FIREBALL, allSkills.SWEEP, allSkills.BACKSTAB, allSkills.REGENERATION };
        for (skill s : all) {
            assertTrue(s.getCost() > 0, s.getName() + " cost");
            assertTrue(s.getAmount() > 0, s.getName() + " amount");
            assertNotNull(s.getDescription());
        }
    }

    @Test
    void skillTypeValues() {
        assertEquals(skillType.ENEMY, skillType.valueOf("ENEMY"));
        assertEquals(3, skillType.values().length);
    }

    // ---------- IsClass ----------

    @Test
    void isClassMatchesThePlayersClass() {
        Player mage = new Player(0, 0);
        mage.setPlayerClass("Mage");

        assertTrue(new IsClass("Mage").playerTest(mage));
        assertFalse(new IsClass("Tank").playerTest(mage));
    }

    @Test
    void isClassIsFalseWhenThePlayerHasNoClass() {
        assertFalse(new IsClass("Mage").playerTest(new Player(0, 0)));
    }

    @Test
    void isClassDescribesWhatItNeeds() {
        assertEquals("Requires: Thief", new IsClass("Thief").describe());
    }

    // ---------- Event ----------

    @Test
    void eventKeepsItsData() {
        List<Choice> choices = new ArrayList<>();
        Event event = new Event("chest", "A chest", "An old chest.", choices);

        assertEquals("chest", event.getId());
        assertEquals("A chest", event.getTitle());
        assertEquals("An old chest.", event.getDescription());
        assertSame(choices, event.getChoices());
    }
}
