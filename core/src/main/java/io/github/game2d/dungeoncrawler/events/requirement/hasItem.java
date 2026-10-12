package io.github.game2d.dungeoncrawler.events.requirement;

import io.github.game2d.dungeoncrawler.items.Item;

public class hasItem implements Requirement{
        private final String ItemName;

        public hasItem(String ItemName) { this.ItemName = ItemName; }

        @Override
        public boolean itemTest(Item item) {
            return ItemName.equals(String.valueOf(item.getName()));
        }

        @Override public String describe() { return "Requires: " + ItemName; }
    }

