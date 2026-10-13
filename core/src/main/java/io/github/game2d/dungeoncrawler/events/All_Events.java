package io.github.game2d.dungeoncrawler.events;

import io.github.game2d.dungeoncrawler.events.choices.Choice;
import io.github.game2d.dungeoncrawler.events.effects.Effect;
import io.github.game2d.dungeoncrawler.events.effects.GainGold;
import io.github.game2d.dungeoncrawler.events.effects.GainHealth;
import io.github.game2d.dungeoncrawler.events.effects.LoseHealth;
import io.github.game2d.dungeoncrawler.events.outcome.Outcome;
import io.github.game2d.dungeoncrawler.events.requirement.IsClass;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;


public class All_Events {


    private static final Map<String, Event> ALL = new HashMap<>();

    static {
        register(new Event("shrine", "Old shrine", "A cracked shrine hums softly in the dark.", Arrays.asList(
            new Choice("Take the offering", null,
                new Outcome("As you go to pocket the coins, you feel a sharp pain in your chest. The coins seem to turn to dust.", Arrays.<Effect>asList(new LoseHealth(5)))),
            new Choice("Pray at the altar", null,
                new Outcome("You feel lighter as you pray your sorrows away, and regain a bit of vitality.", Arrays.<Effect>asList(new GainHealth(5)))),
            new Choice("Leave it alone", null,
                new Outcome("You walk away.", Arrays.<Effect>asList()))
        )));
       register(new Event("spike_trap", "Spike Trap", "As you walk down the hallway, you feel your feet slowly sink into the ground, then you hear a click.", Arrays.asList(
            new Choice("Try to brace for impact", null,
                new Outcome("The spike hits you in the chest, you are in great pain.", Arrays.<Effect>asList(new LoseHealth(3)))),
            new Choice("Disarm the trap", new IsClass("Thief") ,
                new Outcome("You keep your foot on the pressure plate, and slowly work your way to the mechanism, successfully disarming it", Arrays.<Effect>asList()))
        )));

    }

    private All_Events() { }

    private static void register(Event event) {
        if (ALL.containsKey(event.getId())) {
            throw new IllegalStateException("Duplicate event id: " + event.getId());
        }
        ALL.put(event.getId(), event);
    }

    public static Event get(String id) {
        Event event = ALL.get(id);
        if (event == null) {
            throw new IllegalArgumentException("Unknown event id: '" + id + "'");
        }
        return event;
    }
}
