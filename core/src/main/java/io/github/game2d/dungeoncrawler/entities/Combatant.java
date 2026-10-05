package io.github.game2d.dungeoncrawler.entities;


public interface Combatant {

    String getName();

    int getHealth();

    int getAttack();

    int getDefense();

    int getInitiative();


    void takeDamage(int damage);

    boolean isAlive();

}
