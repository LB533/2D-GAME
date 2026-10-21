package io.github.game2d.dungeoncrawler.events.effects;

import io.github.game2d.dungeoncrawler.entities.Player;

public class GainInitiative implements Effect{
    private final int amount;
    public GainInitiative(int amount) {
        this.amount = amount;
    }
    @Override public String apply(Player p) { p.bonusInitiative(amount); return "You gain " + amount + " initiative."; }
}

