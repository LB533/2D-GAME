package io.github.game2d.dungeoncrawler.items;

/** Factory for items. Each {@code create()} returns a new object, so two drops are never the same instance. */
public interface ItemMaker {
        Item create();
}
