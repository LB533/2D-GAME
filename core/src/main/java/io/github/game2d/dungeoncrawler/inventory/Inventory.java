package io.github.game2d.dungeoncrawler.inventory;


import io.github.game2d.dungeoncrawler.items.Item;

import java.util.ArrayList;
import java.util.List;

/** A bag of items. It holds any kind of {@link Item}; equipping is handled by the {@link io.github.game2d.dungeoncrawler.events.Battle}. */
public class Inventory {

    private List<Item> items;

    public Inventory() {
        items = new ArrayList<>();
    }

    public void addItem(Item item) {
        items.add(item);
    }

    public void removeItem(Item item) {
        items.remove(item);
    }

    public List<Item> getItems() {
        return items;
    }

    public boolean containsItem(Item item) {
        return items.contains(item);
    }
}
