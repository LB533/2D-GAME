package io.github.game2d.dungeoncrawler.events.effects;

import io.github.game2d.dungeoncrawler.entities.Player;

/** Damages the player. */
public class LoseHealth  implements Effect{
        private final int amount;
        public LoseHealth(int amount) {
            this.amount = amount;
        }
        @Override public String apply(Player p) { p.takeDamage(amount); return "You take " + amount + " damage"; }
    }

