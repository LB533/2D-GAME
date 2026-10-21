package io.github.game2d.dungeoncrawler.items;

/** Armor that adds defense when equipped. */
public class Armor extends Item {

    private int defense;

    public Armor(String name, String description, int defense) {
        super(name, description);
        this.defense = defense;
    }

    public int getArmorDefense() {
        return defense;
    }
}
