package io.github.game2d.dungeoncrawler.items;

/** A shield that adds defense when equipped. */
public class Shield extends Item {
    private int defense;

    public Shield(String name, String description, int defense) {
        super(name, description);
        this.defense = defense;
    }

    public int getShieldDefense() {
        return defense;
    }
}
