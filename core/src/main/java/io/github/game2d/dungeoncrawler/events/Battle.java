package io.github.game2d.dungeoncrawler.events;

import io.github.game2d.dungeoncrawler.entities.Combatant;
import io.github.game2d.dungeoncrawler.entities.Enemy;
import io.github.game2d.dungeoncrawler.entities.Player;
import io.github.game2d.dungeoncrawler.skills.skill;
import io.github.game2d.dungeoncrawler.skills.skillType;

import java.util.ArrayList;
import java.util.List;

import static io.github.game2d.dungeoncrawler.skills.skillType.SELF;
import static io.github.game2d.dungeoncrawler.skills.skillType.ENEMY;
import static io.github.game2d.dungeoncrawler.skills.skillType.ALL_ENEMY;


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



    public int playerAttack(Enemy target) {
        if (isOver() || !playerTurn || !target.isAlive()) return 0;

        int damage = Math.max(1, player.getAttack() - target.getDefense());
        target.takeDamage(damage);
        log.add("You hit an enemy for " + damage + (target.isAlive() ? "" : " - defeated!"));

        playerTurn = false;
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
        playerTurn = false;
        return amount;
    }




    public void enemyPhase() {
        if (isOver() || playerTurn) return;

        for (Enemy enemy : enemies) {
            if (!enemy.isAlive() || !player.isAlive()) continue;
            int damage = Math.max(1, enemy.getAttack() - player.getDefense());
            player.takeDamage(damage);
            log.add("An enemy hits you for " + damage + (player.isAlive() ? "" : " - you died!"));
        }
        playerTurn = true;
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
