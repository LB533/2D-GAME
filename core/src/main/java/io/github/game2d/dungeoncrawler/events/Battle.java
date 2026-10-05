package io.github.game2d.dungeoncrawler.events;

import io.github.game2d.dungeoncrawler.entities.Enemy;
import io.github.game2d.dungeoncrawler.entities.Player;

import java.util.ArrayList;
import java.util.List;

public class Battle {

    private final Player player;
    private final List<Enemy> enemies;
    private final List<String> log = new ArrayList<>();
    private boolean playerTurn;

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



    /** Called when the player picks a target. Returns the damage, or 0 if not allowed. */
    public int playerAttack(Enemy target) {
        if (isOver() || !playerTurn || !target.isAlive()) return 0;

        int damage = calculateDamage(player.getAttack(), target.getDefense());
        target.takeDamage(damage);
        log.add("You hit an enemy for " + damage + (target.isAlive() ? "" : " - defeated!"));

        playerTurn = false;
        return damage;
    }



    /** Called after the player's turn: every living enemy attacks the player. */
    public void enemyPhase() {
        if (isOver() || playerTurn) return;

        for (Enemy enemy : enemies) {
            if (!enemy.isAlive() || !player.isAlive()) continue;
            int damage = calculateDamage(enemy.getAttack(), player.getDefense());
            player.takeDamage(damage);
            log.add("An enemy hits you for " + damage + (player.isAlive() ? "" : " - you died!"));
        }
        playerTurn = true;
    }

    private int calculateDamage(int attack, int defense) {
        return Math.max(1, attack - defense);
    }

    public boolean isPlayerTurn() { return playerTurn; }
    public boolean isOver() { return !player.isAlive() || !anyEnemyAlive(); }
    public boolean playerWon() { return player.isAlive() && !anyEnemyAlive(); }
    public List<String> getLog() { return log; }

    private boolean anyEnemyAlive() {
        for (Enemy e : enemies) if (e.isAlive()) return true;
        return false;
    }
}
