package io.github.game2d.dungeoncrawler.entities;

public class Enemy {
    private float x;
    private float y;
    private int health;
    private int attack;
    private int defense;
    private int initiative;


    public Enemy(float x, float y ) {
        this.x = x;
        this.y = y;

    }

    public void EnemysetStats(
        int health,
        int attack,
        int defense,
        int initiative) {


        this.health = health;
        this.attack = attack;
        this.defense = defense;
        this.initiative = initiative;
    }
}
