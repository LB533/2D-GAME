package io.github.game2d.dungeoncrawler.entities;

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

    public void takeDamage(int damage) {
        health = Math.max(0, health - damage);
    }

    public boolean isAlive() {
        return health > 0;
    }
}
