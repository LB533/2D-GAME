package io.github.game2d.dungeoncrawler.events.requirement;

import io.github.game2d.dungeoncrawler.entities.Player;

/** Requirement: the player must be of a given class, for example "Thief". */
public class IsClass implements Requirement {
    private final String className;

    public IsClass(String className) { this.className = className; }

    @Override public boolean playerTest(Player player) {
        return className.equals(String.valueOf(player.getPlayerClass()));
    }

    @Override public String describe() { return "Requires: " + className; }
}
