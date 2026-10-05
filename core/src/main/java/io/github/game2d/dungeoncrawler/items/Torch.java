package io.github.game2d.dungeoncrawler.items;

public class Torch extends Item{
    private boolean light;

    public Torch (String name, String description) {
        super(name, description);
        this.light = true;
    }

    public boolean canLightPlaces() {
        return light;
    }
}
