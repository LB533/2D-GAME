package io.github.game2d.dungeoncrawler;

import io.github.game2d.dungeoncrawler.entities.Classes.*;
import io.github.game2d.dungeoncrawler.entities.Player;
import io.github.game2d.dungeoncrawler.events.effects.GainGold;
import io.github.game2d.dungeoncrawler.events.effects.GainHealth;
import io.github.game2d.dungeoncrawler.events.effects.LoseHealth;
import io.github.game2d.dungeoncrawler.skills.allSkills;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ClassesAndEffectsTest {

    // ---------- player classes: stats (name, health, magick, attack, defense, initiative) ----------

    @Test
    void tankStats() {
        Player p = new Player(0, 0);
        Tank.applyStats(p);

        assertEquals("Tank", p.getName());
        assertEquals(48, p.getHealth());
        assertEquals(6, p.getMagick());
        assertEquals(5, p.getAttack());
        assertEquals(4, p.getDefense());
        assertEquals(4, p.getInitiative());
    }

    @Test
    void mageStats() {
        Player p = new Player(0, 0);
        Mage.applyStats(p);

        assertEquals("Mage", p.getName());
        assertEquals(24, p.getHealth());
        assertEquals(10, p.getMagick());
        assertEquals(2, p.getAttack());
        assertEquals(2, p.getDefense());
        assertEquals(2, p.getInitiative());
    }

    @Test
    void thiefStats() {
        Player p = new Player(0, 0);
        Thief.applyStats(p);

        assertEquals("Thief", p.getName());
        assertEquals(24, p.getHealth());
        assertEquals(3, p.getMagick());
        assertEquals(4, p.getAttack());
        assertEquals(3, p.getDefense());
        assertEquals(8, p.getInitiative());
    }

    @Test
    void priestStats() {
        Player p = new Player(0, 0);
        Priest.applyStats(p);

        assertEquals("Priest", p.getName());
        assertEquals(40, p.getHealth());
        assertEquals(6, p.getMagick());
        assertEquals(3, p.getAttack());
        assertEquals(3, p.getDefense());
        assertEquals(3, p.getInitiative());
    }

    @Test
    void assassinStats() {
        Player p = new Player(0, 0);
        Assassin.applyStats(p);

        assertEquals("Assassin", p.getName());
        assertEquals(24, p.getHealth());
        assertEquals(6, p.getMagick());
        assertEquals(5, p.getAttack());
        assertEquals(2, p.getDefense());
        assertEquals(6, p.getInitiative());
    }

    // ---------- player classes: class name and starting skill ----------

    @Test
    void tankGetsSweep() {
        Player p = new Player(0, 0);
        Tank.applyPlayerClass(p);

        assertEquals("Tank", p.getPlayerClass());
        assertTrue(p.getSkills().contains(allSkills.SWEEP));
    }

    @Test
    void mageGetsFireball() {
        Player p = new Player(0, 0);
        Mage.applyPlayerClass(p);

        assertEquals("Mage", p.getPlayerClass());
        assertTrue(p.getSkills().contains(allSkills.FIREBALL));
    }

    @Test
    void priestGetsRegeneration() {
        Player p = new Player(0, 0);
        Priest.applyPlayerClass(p);

        assertEquals("Priest", p.getPlayerClass());
        assertTrue(p.getSkills().contains(allSkills.REGENERATION));
    }

    @Test
    void assassinGetsBackstab() {
        Player p = new Player(0, 0);
        Assassin.applyPlayerClass(p);

        assertEquals("Assassin", p.getPlayerClass());
        assertTrue(p.getSkills().contains(allSkills.BACKSTAB));
    }

    @Test
    void thiefHasNoStartingSkill() {
        Player p = new Player(0, 0);
        Thief.applyPlayerClass(p);

        assertEquals("Thief", p.getPlayerClass());
        assertTrue(p.getSkills().isEmpty());
    }

    // ---------- effects ----------

    @Test
    void gainGoldAddsGoldAndSaysSo() {
        Player p = new Player(0, 0);

        String message = new GainGold(10).apply(p);

        assertEquals(10, p.getGold());
        assertEquals("You find 10 gold.", message);
    }

    @Test
    void gainHealthHealsAndSaysSo() {
        Player p = new Player(0, 0);
        Tank.applyStats(p);
        p.takeDamage(10);

        String message = new GainHealth(4).apply(p);

        assertEquals(42, p.getHealth());
        assertEquals("You heal for 4 health", message);
    }

    @Test
    void loseHealthHurtsAndSaysSo() {
        Player p = new Player(0, 0);
        Tank.applyStats(p);

        String message = new LoseHealth(3).apply(p);

        assertEquals(45, p.getHealth());
        assertEquals("You take 3 damage", message);
    }
}
