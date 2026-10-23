package io.github.game2d.dungeoncrawler.events.effects;

import io.github.game2d.dungeoncrawler.entities.Player;

/**
 * A change made to the player by an {@link io.github.game2d.dungeoncrawler.events.outcome.Outcome}:, such as gaining gold or losing health.
 */
public interface Effect {
    /**
     * Applies the change.
     *
     * @return a short message describing what happened, shown to the player
     */
    String apply(Player player);
}



