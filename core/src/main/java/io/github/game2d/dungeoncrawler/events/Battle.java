package io.github.game2d.dungeoncrawler.events;

import io.github.game2d.dungeoncrawler.entities.Combatant;
import io.github.game2d.dungeoncrawler.entities.Enemy;
import io.github.game2d.dungeoncrawler.entities.Player;
import io.github.game2d.dungeoncrawler.skills.skill;


import java.util.ArrayList;
import java.util.List;



/**
 * One turn-based fight between the player and a group of enemies.
 * <p>
 * Flow: the fighter with the highest initiative goes first (the player wins ties). On the
 * player's turn call {@link #playerAttack} or {@link #playerSkill}; this ends the turn and the
 * enemies then act one at a time through {@link #enemyAct} (or all at once with {@link #enemyPhase}).
 * Every action is written to the {@link #getLog() log}. The battle is over when the player or all enemies are dead.
 * <p>
 * Damage is {@code max(1, attack - defense)}, so every hit does at least 1.
 */
public class Battle {

    private final Player player;
    private final List<Enemy> enemies;
    private final List<String> log = new ArrayList<>();
    private boolean playerTurn;

    private int nextEnemy = 0;      // index of the next enemy to act in the current enemy phase
    private int lastActor = -1;     // index of the enemy that acted most recently

    public Battle(Player player, List<Enemy> enemies) {
        this.player = player;
        this.enemies = enemies;
        goingFirst();
    }



    private void goingFirst() {
        int max = 0;
        for (Enemy enemy : enemies) {
            if (enemy.isAlive() && enemy.getInitiative() > max) {
                max = enemy.getInitiative();
            }
        }
        playerTurn = player.getInitiative() >= max;
    }


    /**
     * Attacks one enemy with the player's attack.
     *
     * @param target the enemy to hit
     * @return the damage dealt, or 0 if it is not the player's turn, the battle is over or the target is dead
     */
    public int playerAttack(Enemy target) {
        if (isOver() || !playerTurn || !target.isAlive()) return 0;

        int damage = Math.max(1, player.getAttack() - target.getDefense());
        target.takeDamage(damage);
        log.add("You hit an enemy for " + damage + (target.isAlive() ? "" : " - defeated!"));

        endPlayerTurn();
        return damage;
    }

    /**
     * Uses a skill. {@code SELF} skills heal the player, {@code ENEMY} skills hit one target and
     * {@code ALL_ENEMY} skills hit every living enemy. Costs magick and ends the turn.
     *
     * @param ability the skill to use
     * @param target  the enemy to hit; ignored for SELF and ALL_ENEMY, must be a living enemy of this battle for ENEMY
     * @return the skill's amount, or 0 if nothing happened (wrong turn, not enough magick or invalid target)
     */
    public int playerSkill(skill ability, Combatant target) {
        if (isOver() || !playerTurn) return 0;
        if (player.getMagick() < ability.getCost()) return 0;

        int amount = ability.getAmount();

        switch (ability.getType()) {
            case SELF:
                player.healDamage(amount);
                log.add("You use " + ability.getName() + " and heal for " + amount);
                break;

            case ENEMY:
                if (target == null || !enemies.contains(target) || !target.isAlive()) return 0;
                if (player.getMagick() < ability.getCost()) return 0;
                target.takeDamage(amount);
                log.add("You hit an enemy with " + ability.getName() + " for " + amount);
                break;

            case ALL_ENEMY:
                for (Enemy enemy : enemies) {
                    if (enemy.isAlive()) {
                        enemy.takeDamage(amount);
                    }
                }
                log.add("You hit all enemies with " + ability.getName() + " for " + amount);
                break;

            default:
                return 0;
        }
        player.spendMagick(ability.getCost());
        endPlayerTurn();
        return amount;
    }


    private void endPlayerTurn() {
        playerTurn = false;
        nextEnemy = 0;
    }


    /**
     * Lets the next living enemy attack the player. When the last enemy has acted, the turn returns to the player.
     *
     * @return the damage dealt, or 0 if it is the player's turn or the battle is over
     */
    public int enemyAct() {
        if (isOver() || playerTurn) return 0;

        skipDeadEnemies();
        if (nextEnemy >= enemies.size()) {
            endEnemyPhase();
            return 0;
        }

        lastActor = nextEnemy;
        Enemy enemy = enemies.get(nextEnemy);
        nextEnemy++;

        int damage = Math.max(1, enemy.getAttack() - player.getDefense());
        player.takeDamage(damage);
        log.add(enemy.getName() + " hits you for " + damage + (player.isAlive() ? "" : " - you died!"));


        skipDeadEnemies();
        if (nextEnemy >= enemies.size()) endEnemyPhase();
        return damage;
    }

    /** Runs {@link #enemyAct} until it is the player's turn again or the battle ends. */
    public void enemyPhase() {
        while (!playerTurn && !isOver()) enemyAct();
    }

    private void skipDeadEnemies() {
        while (nextEnemy < enemies.size() && !enemies.get(nextEnemy).isAlive()) nextEnemy++;
    }

    private void endEnemyPhase() {
        nextEnemy = 0;
        playerTurn = true;
    }


    public boolean isPlayerTurn() { return playerTurn; }
    /** @return true when the player or every enemy is dead */
    public boolean isOver() { return !player.isAlive() || !anyEnemyAlive(); }
    /** @return true when the player is alive and every enemy is dead */
    public boolean playerWon() { return player.isAlive() && !anyEnemyAlive(); }
    public List<String> getLog() { return log; }

    /** @return index of the enemy that acted last, or -1 if none has yet (used to animate it) */
    public int getLastActor() { return lastActor; }

    private boolean anyEnemyAlive() {
        for (Enemy e : enemies) if (e.isAlive()) return true;
        return false;
    }
}
