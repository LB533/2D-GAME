package io.github.game2d.dungeoncrawler.items;

public class Treasure {
    boolean locked;
    int gold;
    boolean opened;
    Item item;

    public Treasure(boolean locked, int gold, boolean opened, Item item){
        this.locked = locked;
        this.gold = gold;
        this.opened = opened;
        this.item = item;
    }
}
