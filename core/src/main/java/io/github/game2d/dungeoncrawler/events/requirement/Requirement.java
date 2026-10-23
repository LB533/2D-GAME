package io.github.game2d.dungeoncrawler.events.requirement;

import io.github.game2d.dungeoncrawler.entities.Player;
import io.github.game2d.dungeoncrawler.items.Item;

/**
 * A condition that decides whether a {@link io.github.game2d.dungeoncrawler.events.choices.Choice}: can be picked.
 * <p>
 * Override {@link #playerTest} to test the player or {@link #itemTest} to test a single item.
 * Both default to "true".
 */
public interface Requirement {
        /** @return true if the player satisfies the requirement */
        default boolean playerTest(Player player) {
            return true;
        }

        /** @return true if this single item satisfies the requirement */
        default boolean itemTest(Item item) {
            return true;
        };

        /** @return text shown to the player explaining what is needed */
        public String describe();
 }

