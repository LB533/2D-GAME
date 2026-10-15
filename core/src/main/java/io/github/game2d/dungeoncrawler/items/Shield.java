package io.github.game2d.dungeoncrawler.items;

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
