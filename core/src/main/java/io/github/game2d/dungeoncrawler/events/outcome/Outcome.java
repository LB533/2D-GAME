package io.github.game2d.dungeoncrawler.events.outcome;

import io.github.game2d.dungeoncrawler.events.effects.Effect;

import java.util.List;

public class Outcome {
        String text;                      // shown after choosing
        List<Effect> effects;


        public Outcome( String text, List<Effect> effects){
            this.text = text;
            this.effects = effects;

        }

        public String getText() {
            return text;
        }

        public List<Effect> getEffects() {
            return effects;
        }
}
