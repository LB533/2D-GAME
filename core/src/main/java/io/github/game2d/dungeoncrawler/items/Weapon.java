package io.github.game2d.dungeoncrawler.items;

/** A weapon that adds damage to the player's attack when equipped. */
public class Weapon extends Item {

    private int damage;

    public Weapon(String name, String description, int damage) {
        super(name, description);
        this.damage = damage;
    }

    public int getDamage() {
        return damage;
    }
}
