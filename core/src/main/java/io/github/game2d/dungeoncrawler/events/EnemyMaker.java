package io.github.game2d.dungeoncrawler.events;

import io.github.game2d.dungeoncrawler.entities.Enemy;

/** Factory for enemies. Each call to {@code create()} returns a new, fully configured {@link Enemy}. */
public interface EnemyMaker {
    Enemy create();
}
