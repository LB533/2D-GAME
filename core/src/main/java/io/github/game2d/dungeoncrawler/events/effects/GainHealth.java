package io.github.game2d.dungeoncrawler.events.effects;

import io.github.game2d.dungeoncrawler.entities.Player;

/** Heals the player, up to their maximum health. */
public class GainHealth implements Effect {
    private final int amount;
    public GainHealth(int amount) {
        this.amount = amount;
    }
    @Override public String apply(Player p) { p.healDamage(amount); return "You heal for " + amount + " health"; }
}
