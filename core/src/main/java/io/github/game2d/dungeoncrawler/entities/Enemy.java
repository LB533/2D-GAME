package io.github.game2d.dungeoncrawler.entities;

/**
 * A monster fought in a {@link io.github.game2d.dungeoncrawler.events.Battle}:.
 * <p>
 * Stats are filled in by the classes in {@code entities.Enemies} through {@link #EnemysetStats}.
 */
public class Enemy implements Combatant {
    private float x;
    private float y;
    private String name;
    private int health;
    private int attack;
    private int defense;
    private int initiative;


    public Enemy(float x, float y ) {
        this.x = x;
        this.y = y;

    }

    /** Sets name and stats. Health starts at the given value. */
    public void EnemysetStats(
        String name,
        int health,
        int attack,
        int defense,
        int initiative) {

        this.name = name;
        this.health = health;
        this.attack = attack;
        this.defense = defense;
        this.initiative = initiative;
    }

    @Override
    public String getName(){
        return name;
    }
    @Override
    public int getHealth() {
        return health;
    }

    @Override
    public int getAttack() {
        return attack;
    }

    @Override
    public int getDefense() {
        return defense;
    }

    @Override
    public int getInitiative() {
        return initiative;
    }

    /** Lowers health by {@code damage}; never below 0. */
    public void takeDamage(int damage) {
        health = Math.max(0, health - damage);
    }

    public boolean isAlive() {
        return health > 0;
    }
}
