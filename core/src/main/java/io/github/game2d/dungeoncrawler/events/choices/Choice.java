package io.github.game2d.dungeoncrawler.events.choices;

import io.github.game2d.dungeoncrawler.entities.Player;
import io.github.game2d.dungeoncrawler.events.outcome.Outcome;
import io.github.game2d.dungeoncrawler.events.requirement.Requirement;

/**
 * One option in an {@link io.github.game2d.dungeoncrawler.events.Event}:.
 * <p>
 * It can have an optional {@link Requirement}; without one the choice is open to everyone.
 */
public class Choice {
    String label;
    Requirement requirement;          // null = always available
    Outcome outcome;
    /**
     * @param label       text shown on the button
     * @param requirement condition to pick this choice, or {@code null} for none
     * @param outcome     what happens when it is picked
     */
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

    /** @return true if there is no requirement, or the player passes it */
    public boolean isAvailable(Player player) {
        return requirement == null || requirement.playerTest(player);
    }

    /** @return the requirement text shown when the choice is locked, or "" if there is none */
    public String getLockedReason() {
        return requirement == null ? "" : requirement.describe();
    }



}
