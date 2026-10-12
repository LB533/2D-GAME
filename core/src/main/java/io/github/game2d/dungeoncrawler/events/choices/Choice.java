package io.github.game2d.dungeoncrawler.events.choices;

import io.github.game2d.dungeoncrawler.entities.Player;
import io.github.game2d.dungeoncrawler.events.outcome.Outcome;
import io.github.game2d.dungeoncrawler.events.requirement.Requirement;

public class Choice {
    String label;
    Requirement requirement;          // null = always available
    Outcome outcome;
    public Choice (String label, Requirement requirement, Outcome outcome){
        this.label = label;
        this.requirement = requirement;
        this.outcome = outcome;
    }

    public String getLabel() {
        return label;
    }

    public Outcome getOutcome() {
        return outcome;
    }

    public boolean isAvailable(Player player) {
        return requirement == null || requirement.playerTest(player);
    }

    public String getLockedReason() {
        return requirement == null ? "" : requirement.describe();
    }



}
