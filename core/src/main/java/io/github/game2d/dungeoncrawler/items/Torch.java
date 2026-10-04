package io.github.game2d.dungeoncrawler.items;

public class Torch {
    private boolean light;

    public Torch (String name, String description) {
        super();
        this.light = true;
    }

    public boolean canLightPlaces() {
        return light;
    }
}
