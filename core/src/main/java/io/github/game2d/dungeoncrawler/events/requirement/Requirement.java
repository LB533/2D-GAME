package io.github.game2d.dungeoncrawler.events.requirement;

import io.github.game2d.dungeoncrawler.entities.Player;
import io.github.game2d.dungeoncrawler.items.Item;

public interface Requirement {
        default boolean playerTest(Player player) {
            return true;
        }
        default boolean itemTest(Item item) {
            return true;
        };

        public String describe();
 }

