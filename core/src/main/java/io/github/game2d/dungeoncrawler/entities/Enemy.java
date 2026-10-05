package io.github.game2d.dungeoncrawler.entities;

public class Enemy {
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

    public int getHealth() {
        return health;
    }

    public int getAttack() {
        return attack;
    }

    public int getDefense() {
        return defense;
    }

    public int getInitiative() {
        return initiative;
    }

    public void takeDamage(int amount) {
        health = Math.max(0, health - amount);
    }

    public boolean isAlive() {
        return health > 0;
    }






}
