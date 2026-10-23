package io.github.game2d.dungeoncrawler;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import io.github.game2d.dungeoncrawler.entities.Player;
import io.github.game2d.dungeoncrawler.events.Event;
import io.github.game2d.dungeoncrawler.events.choices.Choice;
import io.github.game2d.dungeoncrawler.events.effects.Effect;
import io.github.game2d.dungeoncrawler.events.outcome.Outcome;
import io.github.game2d.dungeoncrawler.events.requirement.IsClass;
import io.github.game2d.dungeoncrawler.events.requirement.Requirement;
import io.github.game2d.dungeoncrawler.events.requirement.hasItem;
import io.github.game2d.dungeoncrawler.items.All_Items;
import org.junit.jupiter.api.Test;

class EventSystemTest {

    private Player player(String playerClass) {
        Player p = new Player(0, 0);
        p.PlayersetStats(playerClass, 20, 10, 5, 3, 4);
        p.setPlayerClass(playerClass);
        return p;
    }

    private Outcome emptyOutcome() {
        return new Outcome("Nothing happens.", new ArrayList<Effect>());
    }

    // ---------- Requirement defaults ----------

    @Test
    void requirementsPassByDefault() {
        Requirement plain = new Requirement() {
            @Override public String describe() { return "plain"; }
        };

        assertTrue(plain.playerTest(player("Tank")));
        assertTrue(plain.itemTest(All_Items.torch()));
    }

    @Test
    void hasItemDoesNotLockAChoiceByItself() {
        // hasItem only overrides itemTest, so Choice.isAvailable (which calls playerTest) stays true.
        Choice choice = new Choice("Use the rope", new hasItem("Rope"), emptyOutcome());

        assertTrue(choice.isAvailable(player("Tank")));
    }

    // ---------- Choice ----------

    @Test
    void choiceWithoutRequirementIsAlwaysAvailable() {
        Choice choice = new Choice("Open it", null, emptyOutcome());

        assertTrue(choice.isAvailable(player("Tank")));
        assertEquals("", choice.getLockedReason());
    }

    @Test
    void choiceIsLockedForTheWrongClass() {
        Choice choice = new Choice("Pick the lock", new IsClass("Thief"), emptyOutcome());

        assertFalse(choice.isAvailable(player("Tank")));
        assertEquals("Requires: Thief", choice.getLockedReason());
    }

    @Test
    void choiceIsOpenForTheRightClass() {
        Choice choice = new Choice("Pick the lock", new IsClass("Thief"), emptyOutcome());

        assertTrue(choice.isAvailable(player("Thief")));
    }

    @Test
    void choiceKeepsItsLabelAndOutcome() {
        Outcome outcome = emptyOutcome();
        Choice choice = new Choice("Open it", null, outcome);

        assertEquals("Open it", choice.getLabel());
        assertSame(outcome, choice.getOutcome());
    }

    // ---------- Outcome and Effect ----------

    @Test
    void outcomeKeepsItsTextAndEffects() {
        List<Effect> effects = new ArrayList<>();
        Outcome outcome = new Outcome("You find a coin.", effects);

        assertEquals("You find a coin.", outcome.getText());
        assertSame(effects, outcome.getEffects());
    }

    @Test
    void effectsChangeThePlayerAndReturnAMessage() {
        Player hero = player("Tank");
        hero.takeDamage(10);
        Effect heal = new Effect() {
            @Override
            public String apply(Player p) {
                p.healDamage(4);
                return "You recover 4 health.";
            }
        };

        String message = heal.apply(hero);

        assertEquals("You recover 4 health.", message);
        assertEquals(14, hero.getHealth());
    }

    @Test
    void anOutcomeCanApplyEveryEffectInOrder() {
        Player hero = player("Tank");
        hero.takeDamage(10);
        List<Effect> effects = Arrays.asList(
            new Effect() { @Override public String apply(Player p) { p.healDamage(3); return "a"; } },
            new Effect() { @Override public String apply(Player p) { p.takeDamage(1); return "b"; } }
        );
        Outcome outcome = new Outcome("Mixed luck.", effects);

        StringBuilder messages = new StringBuilder();
        for (Effect effect : outcome.getEffects()) messages.append(effect.apply(hero));

        assertEquals("ab", messages.toString());
        assertEquals(12, hero.getHealth());
    }

    // ---------- full event ----------

    @Test
    void eventFiltersChoicesByAvailability() {
        List<Choice> choices = Arrays.asList(
            new Choice("Walk away", null, emptyOutcome()),
            new Choice("Pick the lock", new IsClass("Thief"), emptyOutcome()),
            new Choice("Cast a spell", new IsClass("Mage"), emptyOutcome())
        );
        Event event = new Event("door", "A door", "A locked door.", choices);
        Player mage = player("Mage");

        int available = 0;
        for (Choice choice : event.getChoices()) {
            if (choice.isAvailable(mage)) available++;
        }

        assertEquals(2, available);   // "Walk away" and "Cast a spell"
    }
}
