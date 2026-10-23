package io.github.game2d.dungeoncrawler.events.effects;

import io.github.game2d.dungeoncrawler.entities.Player;

/** Gives the player gold. */
public class GainGold implements Effect {

        private final int amount;
        public GainGold(int amount) {
            this.amount = amount;
        }
        @Override public String apply(Player p) { p.addGold(amount); return "You find " + amount + " gold."; }

}
