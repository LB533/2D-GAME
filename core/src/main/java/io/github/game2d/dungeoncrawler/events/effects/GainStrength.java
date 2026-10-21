package io.github.game2d.dungeoncrawler.events.effects;

import io.github.game2d.dungeoncrawler.entities.Player;


public class GainStrength implements Effect {
    private final int amount;

    public GainStrength(int amount) {
        this.amount = amount;
    }

    @Override
    public String apply(Player p) {
        p.bonusAttack(amount);
        return "You gain " + amount + " strength.";
    }
}
