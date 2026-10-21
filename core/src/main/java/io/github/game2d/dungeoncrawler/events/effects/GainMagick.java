package io.github.game2d.dungeoncrawler.events.effects;

import io.github.game2d.dungeoncrawler.entities.Player;

public class GainMagick implements Effect{
        private final int amount;
        public GainMagick(int amount) {
            this.amount = amount;
        }
        @Override public String apply(Player p) { p.gainMagick(amount); return "You recover " + amount + " magick.";
        }
}
