package io.github.game2d.dungeoncrawler.events.effects;

import io.github.game2d.dungeoncrawler.entities.Player;

public class GainDefense implements Effect{
    private final int amount;
    public GainDefense(int amount) {
        this.amount = amount;
    }
    @Override public String apply(Player p) { p.bonusDefense(amount); return "You gain " + amount + " defense."; }
}
