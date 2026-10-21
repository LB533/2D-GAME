package io.github.game2d.dungeoncrawler.entities;

/**
 * Anything that can take part in a {@link io.github.game2d.dungeoncrawler.events.Battle}: the player or an enemy.
 * <p>
 * Exposes the stats a battle needs and the two operations it performs on its fighters.
 */
public interface Combatant {

    String getName();

    int getHealth();

    int getAttack();

    int getDefense();

    int getInitiative();


    void takeDamage(int damage);

    boolean isAlive();

}
