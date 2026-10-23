package io.github.game2d.dungeoncrawler;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import java.util.List;

import io.github.game2d.dungeoncrawler.entities.Player;
import io.github.game2d.dungeoncrawler.events.All_Events;
import io.github.game2d.dungeoncrawler.events.Event;
import io.github.game2d.dungeoncrawler.events.choices.Choice;
import io.github.game2d.dungeoncrawler.events.effects.Effect;
import org.junit.jupiter.api.Test;

class AllEventsTest {

    private static final List<String> IDS = Arrays.asList(
        "shrine", "spike_trap", "chest",
        "poison_spring", "glowing_mushrooms", "spore_cloud", "dead_adventurer",
        "thin_ice", "frozen_fountain", "falling_icicles", "frozen_traveler",
        "poison_chest", "rotten_chest", "poison_dart_trap", "gas_vent",
        "ice_chest", "island_chest", "ice_spikes", "avalanche"
    );

    private Player hero(String playerClass) {
        Player p = new Player(0, 0);
        p.PlayersetStats("Hero", 100, 10, 5, 3, 4);
        p.setPlayerClass(playerClass);
        return p;
    }

    // ---------- lookup ----------

    @Test
    void everyEventCanBeLoadedById() {
        for (String id : IDS) {
            Event event = All_Events.get(id);
            assertNotNull(event, id);
            assertEquals(id, event.getId());
        }
    }

    @Test
    void unknownEventIdThrows() {
        assertThrows(IllegalArgumentException.class, () -> All_Events.get("does_not_exist"));
    }

    // ---------- every event is well formed ----------

    @Test
    void everyEventHasTextAndChoices() {
        for (String id : IDS) {
            Event event = All_Events.get(id);
            assertFalse(event.getTitle().isEmpty(), id + " title");
            assertFalse(event.getDescription().isEmpty(), id + " description");
            assertFalse(event.getChoices().isEmpty(), id + " choices");
        }
    }

    @Test
    void everyChoiceHasALabelAndAnOutcome() {
        for (String id : IDS) {
            for (Choice choice : All_Events.get(id).getChoices()) {
                assertFalse(choice.getLabel().isEmpty(), id + " label");
                assertNotNull(choice.getOutcome(), id + " outcome");
                assertFalse(choice.getOutcome().getText().isEmpty(), id + " outcome text");
                assertNotNull(choice.getOutcome().getEffects(), id + " effects");
            }
        }
    }

    @Test
    void everyEventHasAChoiceForAnyone() {
        // a player of a class without a special option must never be stuck
        for (String id : IDS) {
            boolean open = false;
            for (Choice choice : All_Events.get(id).getChoices()) {
                if (choice.isAvailable(hero("NoSuchClass"))) open = true;
            }
            assertTrue(open, id + " has no choice without a requirement");
        }
    }

    @Test
    void everyEffectCanBeApplied() {
        for (String id : IDS) {
            for (Choice choice : All_Events.get(id).getChoices()) {
                Player p = hero("Tank");
                for (Effect effect : choice.getOutcome().getEffects()) {
                    String message = effect.apply(p);
                    assertNotNull(message, id);
                    assertFalse(message.isEmpty(), id);
                }
            }
        }
    }

    // ---------- a few exact outcomes ----------

    private void choose(String eventId, int choiceIndex, Player p) {
        Choice choice = All_Events.get(eventId).getChoices().get(choiceIndex);
        for (Effect effect : choice.getOutcome().getEffects()) effect.apply(p);
    }

    @Test
    void shrineOfferingHurts() {
        Player p = hero("Tank");

        choose("shrine", 0, p);

        assertEquals(95, p.getHealth());
    }

    @Test
    void thiefGetsMoreFromTheChest() {
        Player normal = hero("Tank");
        Player thief = hero("Thief");

        choose("chest", 0, normal);
        choose("chest", 1, thief);

        assertEquals(10, normal.getGold());
        assertEquals(30, thief.getGold());
    }

    @Test
    void thiefChoiceIsLockedForOtherClasses() {
        Choice unlock = All_Events.get("chest").getChoices().get(1);

        assertTrue(unlock.isAvailable(hero("Thief")));
        assertFalse(unlock.isAvailable(hero("Tank")));
        assertEquals("Requires: Thief", unlock.getLockedReason());
    }

    @Test
    void searchingTheSpringPaysGoldAndCostsHealth() {
        Player p = hero("Tank");

        choose("poison_spring", 1, p);

        assertEquals(15, p.getGold());
        assertEquals(98, p.getHealth());
    }

    @Test
    void walkingAwayChangesNothing() {
        Player p = hero("Tank");

        choose("poison_spring", 3, p);

        assertEquals(100, p.getHealth());
        assertEquals(0, p.getGold());
    }
}
