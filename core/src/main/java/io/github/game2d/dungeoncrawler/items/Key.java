package io.github.game2d.dungeoncrawler.items;

/** A key item, used to open doors and chests. */
public class Key extends Item {
    private boolean opening;

    public Key (String name, String description) {
        super(name,description);
        this.opening = true;
    }

    public boolean canOpenDoors() {
        return opening;
    }
}
