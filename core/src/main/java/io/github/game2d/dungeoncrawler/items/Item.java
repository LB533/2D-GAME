package io.github.game2d.dungeoncrawler.items;

/** Anything the player can pick up: it has a name and a description. */
public class Item {
    private String name;
    private String description;

    public Item(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }
}
