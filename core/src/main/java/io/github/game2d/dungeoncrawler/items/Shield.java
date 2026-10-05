package io.github.game2d.dungeoncrawler.items;

public class Shield {
    private int defense;

    public Shield(String name, String description, int defense) {
        super();
        this.defense = defense;
    }

    public int getDefense() {
        return defense;
    }
}
