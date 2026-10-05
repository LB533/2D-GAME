package io.github.game2d.dungeoncrawler.items;

public class Rope extends Item{
    private boolean access;

    public Rope (String name, String description) {
        super("A rope", "Can be useful to access certain places");
        this.access = true;
    }

    public boolean canAccessPlaces() {
        return access;
    }
}

