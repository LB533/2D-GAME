package io.github.game2d.dungeoncrawler.events;

import io.github.game2d.dungeoncrawler.entities.Combatant;
import io.github.game2d.dungeoncrawler.entities.Enemy;
import io.github.game2d.dungeoncrawler.entities.Player;
import io.github.game2d.dungeoncrawler.skills.skill;


import java.util.ArrayList;
import java.util.List;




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



    public int playerAttack(Enemy target) {
        if (isOver() || !playerTurn || !target.isAlive()) return 0;

        int damage = Math.max(1, player.getAttack() - target.getDefense());
        target.takeDamage(damage);
        log.add("You hit an enemy for " + damage + (target.isAlive() ? "" : " - defeated!"));

        endPlayerTurn();
        return damage;
    }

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
                return 0;   // ALLY (and anything else) isn't supported yet
        }
        player.spendMagick(ability.getCost());
        endPlayerTurn();
        return amount;
    }


    private void endPlayerTurn() {
        playerTurn = false;
        nextEnemy = 0;
    }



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
    public boolean isOver() { return !player.isAlive() || !anyEnemyAlive(); }
    public boolean playerWon() { return player.isAlive() && !anyEnemyAlive(); }
    public List<String> getLog() { return log; }

    /** Index (in the enemy list) of the enemy that attacked most recently, or -1. */
    public int getLastActor() { return lastActor; }

    private boolean anyEnemyAlive() {
        for (Enemy e : enemies) if (e.isAlive()) return true;
        return false;
    }
}
