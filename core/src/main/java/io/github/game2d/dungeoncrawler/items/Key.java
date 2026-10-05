package io.github.game2d.dungeoncrawler.items;

public class Key extends Item {
    private boolean opening;

    public Key (String name, String description) {
        super("Key", "Can open doors.");
        this.opening = true;
    }

    public boolean canOpenDoors() {
        return opening;
    }
}
