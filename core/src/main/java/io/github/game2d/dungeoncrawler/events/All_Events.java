package io.github.game2d.dungeoncrawler.events;

import io.github.game2d.dungeoncrawler.events.choices.Choice;
import io.github.game2d.dungeoncrawler.events.effects.*;
import io.github.game2d.dungeoncrawler.events.outcome.Outcome;
import io.github.game2d.dungeoncrawler.events.requirement.IsClass;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * Catalog of every {@link Event}, looked up by id (for example {@code All_Events.get("chest")}).
 * <p>
 * Events are registered once when the class loads. Ids must be unique, or loading fails
 * with an {@link IllegalStateException}. Unknown ids throw {@link IllegalArgumentException}.
 */
public class All_Events {


    private static final Map<String, Event> ALL = new HashMap<>();

    //tutorial map
    static {
        register(new Event("shrine", "Old shrine", "A cracked shrine hums softly in the dark.", Arrays.asList(
            new Choice("Take the offering", null,
                new Outcome("As you go to pocket the coins, you feel a sharp pain in your chest. The coins seem to turn to dust.", Arrays.<Effect>asList(new LoseHealth(5)))),
            new Choice("Pray at the altar", null,
                new Outcome("You feel lighter as you pray your sorrows away, and regain a bit of vitality. Your mind feels clearer, too.", Arrays.<Effect>asList(new GainHealth(5), new GainMagick(2)))),
            new Choice("Leave it alone", null,
                new Outcome("You walk away.", Arrays.<Effect>asList()))
        )));
        register(new Event("spike_trap", "Spike Trap", "As you walk down the hallway, you feel your feet slowly sink into the ground, then you hear a click.", Arrays.asList(
            new Choice("Try to brace for impact", null,
                new Outcome("The spike hits you in the chest, you are in great pain. You grit your teeth, and your body hardens a little.", Arrays.<Effect>asList(new LoseHealth(3), new GainDefense(1)))),
            new Choice("Disarm the trap", new IsClass("Thief") ,
                new Outcome("You keep your foot on the pressure plate, and slowly work your way to the mechanism, successfully disarming it. Staying that still sharpens your reflexes.", Arrays.<Effect>asList(new GainInitiative(1))))
        )));
        register(new Event("chest", "Locked Chest", "Having dispatched the monsters guarding it, you see a chest in front of you, seemingly waiting for your arrival.", Arrays.asList(
            new Choice("Open the chest", null,
                new Outcome("As you try to open the chest, you realise that it is locked. You try to force your way into opening it, ultimately succeeding, but destroying some valuables in the process", Arrays.<Effect>asList(new GainGold(10)))),
            new Choice("Unlock the chest", new IsClass("Thief") ,
                new Outcome("With the agility of a weasel, you manage to lockpick it quite easily, and without damaging anything", Arrays.<Effect>asList(new GainGold(30))))
        )));

        // poison map events
        register(new Event("poison_spring", "Bubbling Spring", "A green spring bubbles quietly between the rocks. The air smells sweet and wrong.", Arrays.asList(
            new Choice("Drink from the spring", null,
                new Outcome("It tastes like honey for a second. Then your stomach twists and you double over.", Arrays.<Effect>asList(new LoseHealth(6)))),
            new Choice("Search the bottom", null,
                new Outcome("You plunge your arm into the slime and pull out a few coins. Your skin burns where the water touched it.", Arrays.<Effect>asList(new GainGold(15), new LoseHealth(2)))),
            new Choice("Purify the water", new IsClass("Priest"),
                new Outcome("A short prayer turns the spring clear. You drink, and feel restored, with your focus renewed.", Arrays.<Effect>asList(new GainHealth(8), new GainMagick(2)))),
            new Choice("Walk past", null,
                new Outcome("You hold your breath and move on.", Arrays.<Effect>asList()))
        )));
        register(new Event("glowing_mushrooms", "Glowing Mushrooms", "A cluster of pale mushrooms glows in the corner, pulsing like a slow heartbeat.", Arrays.asList(
            new Choice("Eat one", null,
                new Outcome("It is chewy and bitter. Moments later, the room starts to spin, and your fingertips tingle with strange energy.", Arrays.<Effect>asList(new LoseHealth(4), new GainMagick(3)))),
            new Choice("Pick them with a cloth", null,
                new Outcome("You wrap them carefully. Someone in town will pay well for these.", Arrays.<Effect>asList(new GainGold(12)))),
            new Choice("Burn them", new IsClass("Mage"),
                new Outcome("The flames eat the mushrooms and leave glittering crystals in the ashes. You feel the leftover magick settle into you.", Arrays.<Effect>asList(new GainGold(20), new GainMagick(2))))
        )));
        register(new Event("spore_cloud", "Spore Cloud", "A thick yellow cloud fills the corridor. Something metallic glints in the middle of it.", Arrays.asList(
            new Choice("Run through it", null,
                new Outcome("You sprint through with your sleeve over your mouth, coughing the whole way. You come out faster than you went in.", Arrays.<Effect>asList(new LoseHealth(2), new GainInitiative(1)))),
            new Choice("Wade in and grab the glint", null,
                new Outcome("You find a purse in the haze. Your lungs burn by the time you get out.", Arrays.<Effect>asList(new GainGold(20), new LoseHealth(5)))),
            new Choice("Blow the cloud away", new IsClass("Mage"),
                new Outcome("A gust of wind clears the air. The purse is lying on the ground, untouched.", Arrays.<Effect>asList(new GainGold(20))))
        )));
        register(new Event("dead_adventurer", "Fallen Adventurer", "An adventurer lies against the wall, skin tinted green. His pack is still on his back.", Arrays.asList(
            new Choice("Loot the body", null,
                new Outcome("You take his gold. The ring on his finger was coated in poison, and you feel it in your hand.", Arrays.<Effect>asList(new GainGold(20), new LoseHealth(4)))),
            new Choice("Check his pockets carefully", new IsClass("Thief"),
                new Outcome("You spot the poisoned needle in time and slip it out of the way before taking his gold. Next time, you will be even quicker.", Arrays.<Effect>asList(new GainGold(20), new GainInitiative(1)))),
            new Choice("Say a prayer for him", new IsClass("Priest"),
                new Outcome("You kneel beside him. A calm warmth settles over you, like a shield.", Arrays.<Effect>asList(new GainHealth(6), new GainDefense(1)))),
            new Choice("Leave him in peace", null,
                new Outcome("You nod to him and walk on.", Arrays.<Effect>asList()))
        )));

        //ice map events
        register(new Event("thin_ice", "Thin Ice", "The floor ahead is a sheet of pale ice. Dark water shows through it, and the ice creaks under your first step.", Arrays.asList(
            new Choice("Cross quickly", null,
                new Outcome("The ice cracks behind you. You tumble into the freezing water for a moment before you scramble out.", Arrays.<Effect>asList(new LoseHealth(4)))),
            new Choice("Take the long way around", null,
                new Outcome("It costs you time, but you stay dry.", Arrays.<Effect>asList())),
            new Choice("Slide across lightly", new IsClass("Assassin"),
                new Outcome("You glide over the ice without a sound and find a small frozen chest on the far side. Moving that lightly makes you feel quicker.", Arrays.<Effect>asList(new GainGold(15), new GainInitiative(1))))
        )));
        register(new Event("frozen_fountain", "Frozen Fountain", "A fountain stands frozen mid-spray, coins glittering inside the ice.", Arrays.asList(
            new Choice("Chip out the coins", null,
                new Outcome("It takes a while, and your fingers go numb, but you free a few coins.", Arrays.<Effect>asList(new GainGold(10)))),
            new Choice("Melt the ice", new IsClass("Mage"),
                new Outcome("The ice melts, and the clear water that spills out is warm and soothing. You drink, and feel better, with magick humming in your veins.", Arrays.<Effect>asList(new GainHealth(8), new GainMagick(2)))),
            new Choice("Leave it alone", null,
                new Outcome("You admire the frozen spray for a moment and move on.", Arrays.<Effect>asList()))
        )));
        register(new Event("falling_icicles", "Falling Icicles", "The ceiling is covered in long icicles. One falls and shatters at your feet.", Arrays.asList(
            new Choice("Dash under them", null,
                new Outcome("You make it across, but one icicle clips your shoulder.", Arrays.<Effect>asList(new LoseHealth(3)))),
            new Choice("Raise your shield and walk", new IsClass("Tank"),
                new Outcome("Ice hammers against your shield, and you walk through without a scratch. You learn how to angle it better.", Arrays.<Effect>asList(new GainDefense(1)))),
            new Choice("Back away slowly", null,
                new Outcome("You find another path, but the cold slowly gets to you.", Arrays.<Effect>asList(new LoseHealth(1))))
        )));
        register(new Event("frozen_traveler", "Frozen Traveler", "A traveler is trapped inside a block of ice. His eyes are open, and they follow you.", Arrays.asList(
            new Choice("Search his pack through the ice", null,
                new Outcome("You reach through a crack and pull out some coins. The frost bites your hand.", Arrays.<Effect>asList(new GainGold(15), new LoseHealth(2)))),
            new Choice("Thaw him with fire", new IsClass("Mage"),
                new Outcome("The ice melts away. The traveler gasps, thanks you, and presses a purse into your hands.", Arrays.<Effect>asList(new GainGold(25)))),
            new Choice("Pray for him", new IsClass("Priest"),
                new Outcome("Your prayer warms the air around you, and the cold leaves your bones.", Arrays.<Effect>asList(new GainHealth(5)))),
            new Choice("Leave him", null,
                new Outcome("You turn away. His eyes seem to follow you until you're out of sight.", Arrays.<Effect>asList()))
        )));
        // ---------- poison map: chests ----------
        register(new Event("poison_chest", "Slimy Chest", "A chest sits in a puddle of green slime. The wood is soft and the lock is barely holding on.", Arrays.asList(
            new Choice("Open it with your bare hands", null,
                new Outcome("The lid comes off easily, and so does a layer of your skin. You grab the coins and pull back.", Arrays.<Effect>asList(new GainGold(15), new LoseHealth(3)))),
            new Choice("Wipe off the slime first", null,
                new Outcome("It takes a while, but you clean the chest and open it safely. Half the coins are rotten, but some are still good.", Arrays.<Effect>asList(new GainGold(10)))),
            new Choice("Pick the lock around the slime", new IsClass("Thief"),
                new Outcome("Your thin tools slip between the slime and the lock. The chest opens with a satisfying click.", Arrays.<Effect>asList(new GainGold(30))))
        )));
        register(new Event("rotten_chest", "Rotten Chest", "A chest covered in pale spores and rot. It looks like it could fall apart at any moment.", Arrays.asList(
            new Choice("Pull the lid open", null,
                new Outcome("The lid snaps off and spores puff into the air. You cough, but you find a handful of coins inside.", Arrays.<Effect>asList(new GainGold(8), new LoseHealth(2)))),
            new Choice("Smash it open", new IsClass("Tank"),
                new Outcome("One heavy blow splits the chest in half. You pick the gold out of the splinters, untouched by the spores, and feel stronger for it.", Arrays.<Effect>asList(new GainGold(20), new GainStrength(1)))),
            new Choice("Leave it", null,
                new Outcome("Some things are better left alone. You walk on.", Arrays.<Effect>asList()))
        )));

        // ---------- poison map: traps ----------
        register(new Event("poison_dart_trap", "Dart Trap", "You hear a faint click under your boot. Small holes line the wall in front of you, and each one is stained green.", Arrays.asList(
            new Choice("Run for it", null,
                new Outcome("Darts hiss past you. One hits your arm, and a cold numbness spreads through it.", Arrays.<Effect>asList(new LoseHealth(5)))),
            new Choice("Drop low and crawl", null,
                new Outcome("You stay below the holes. A single dart grazes your back as you pass.", Arrays.<Effect>asList(new LoseHealth(1)))),
            new Choice("Disarm the trap", new IsClass("Thief"),
                new Outcome("You find the loaded mechanism, jam it with a bit of wire and move on. The wall stays silent, and you feel sharper for it.", Arrays.<Effect>asList(new GainInitiative(1))))
        )));
        register(new Event("gas_vent", "Gas Vent", "A hiss starts somewhere under the floor. A pale green mist begins to leak from a vent ahead.", Arrays.asList(
            new Choice("Hold your breath and run", null,
                new Outcome("You make it through, but your lungs burn and your eyes water.", Arrays.<Effect>asList(new LoseHealth(3)))),
            new Choice("Smash the vent shut", new IsClass("Tank"),
                new Outcome("Your hammer-blow crushes the vent. The hissing stops, and only a little gas escapes.", Arrays.<Effect>asList(new LoseHealth(1)))),
            new Choice("Push the gas back with a gust", new IsClass("Mage"),
                new Outcome("A swirl of wind drives the mist away from you. You walk through clean air.", Arrays.<Effect>asList()))
        )));

        // ---------- ice map: chests ----------
        register(new Event("ice_chest", "Frozen Chest", "A chest is sealed inside a thick block of ice. You can see the gold glittering through it.", Arrays.asList(
            new Choice("Smash the ice", null,
                new Outcome("The ice shatters in all directions. Shards cut your hands, but the chest is yours.", Arrays.<Effect>asList(new GainGold(15), new LoseHealth(2)))),
            new Choice("Chip it out slowly", null,
                new Outcome("It takes ages, and your fingers go numb, but you open the chest unharmed.", Arrays.<Effect>asList(new GainGold(10)))),
            new Choice("Melt the ice", new IsClass("Mage"),
                new Outcome("The ice slowly turns to water. The chest is still dry inside, and it is full.", Arrays.<Effect>asList(new GainGold(25))))
        )));
        register(new Event("island_chest", "Chest on the Ice", "A chest sits alone in the middle of a wide frozen pond, far from the edge. The ice looks thin.", Arrays.asList(
            new Choice("Walk out to it", null,
                new Outcome("The ice groans with every step. You grab the gold and run, and the ice cracks behind you as you reach the shore.", Arrays.<Effect>asList(new GainGold(25), new LoseHealth(3)))),
            new Choice("Slide across on your belly", new IsClass("Assassin"),
                new Outcome("You spread your weight on the ice and slide out silently. The pond doesn't even creak.", Arrays.<Effect>asList(new GainGold(25)))),
            new Choice("Leave it", null,
                new Outcome("You decide the gold isn't worth a swim in freezing water.", Arrays.<Effect>asList()))
        )));

        // ---------- ice map: traps ----------
        register(new Event("ice_spikes", "Ice Spikes", "The floor in front of you is covered by a thin layer of snow. You feel a plate sink under your foot.", Arrays.asList(
            new Choice("Jump back", null,
                new Outcome("Spikes of ice shoot up from the floor. One catches your leg before you get away.", Arrays.<Effect>asList(new LoseHealth(5)))),
            new Choice("Brace with your shield", new IsClass("Tank"),
                new Outcome("The spikes hit your shield with a crash. You are pushed back, but only bruised, and the shield feels more natural in your hand.", Arrays.<Effect>asList(new LoseHealth(1), new GainDefense(1)))),
            new Choice("Disarm the trap", new IsClass("Thief"),
                new Outcome("You carefully brush away the snow and find the plate. You wedge it in place, and the spikes stay buried.", Arrays.<Effect>asList()))
        )));
        register(new Event("avalanche", "Loose Snow", "Heaps of snow cling to the ledge above you. Your footsteps echo, and you hear a deep rumble.", Arrays.asList(
            new Choice("Run", null,
                new Outcome("The snow comes down behind you, and a heavy wave of it knocks you off your feet.", Arrays.<Effect>asList(new LoseHealth(3)))),
            new Choice("Tiptoe past", null,
                new Outcome("Every step is a gamble. A small slide of snow hits your head and shoulders, but nothing worse.", Arrays.<Effect>asList(new LoseHealth(2)))),
            new Choice("Melt the snow before it falls", new IsClass("Mage"),
                new Outcome("A burst of heat turns the ledge to harmless water, and you walk through the drips. The spell leaves you feeling more attuned.", Arrays.<Effect>asList(new GainMagick(2))))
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
