package io.github.game2d.dungeoncrawler.items;

/** Every item in the game, defined once. Classes, shops and chests pick from here. */
public class all_Items {

    // ---------- weapons (damage) ----------
    public static final Weapon WOODEN_CLUB   = new Weapon("Wooden Club", "A crude club. Better than bare hands.", 2);
    public static final Weapon RUSTY_DAGGER  = new Weapon("Rusty Dagger", "Quick and cheap, but dull.", 3);
    public static final Weapon IRON_SWORD    = new Weapon("Iron Sword", "A reliable blade.", 5);
    public static final Weapon STEEL_AXE     = new Weapon("Steel Axe", "Heavy and brutal.", 7);
    public static final Weapon APPRENTICE_STAFF = new Weapon("Apprentice Staff", "A carved staff humming faintly.", 4);

    // ---------- armor (defense) ----------
    public static final Armor LEATHER_ARMOR  = new Armor("Leather Armor", "Light and quiet.", 2);
    public static final Armor CHAINMAIL      = new Armor("Chainmail", "Rings of iron. Rattles a lot.", 4);
    public static final Armor PLATE_ARMOR    = new Armor("Plate Armor", "Heavy steel plates.", 6);

    // ---------- shields (defense) ----------
    public static final Shield WOODEN_SHIELD = new Shield("Wooden Shield", "Splintered but sturdy enough.", 1);
    public static final Shield IRON_SHIELD   = new Shield("Iron Shield", "Dented from many battles.", 3);

    // ---------- potions (type, amount) ----------
    public static final Potion SMALL_HEALING_POTION = new Potion(PotionType.HEALING, 15);
    public static final Potion LARGE_HEALING_POTION = new Potion(PotionType.HEALING, 40);
    public static final Potion WEAK_POISON_POTION   = new Potion(PotionType.POISON, 5);
    public static final Potion STRONG_POISON_POTION = new Potion(PotionType.POISON, 12);

    // ---------- utility ----------
    public static final Key IRON_KEY = new Key("Iron Key", "Opens an old iron door.");
    public static final Rope ROPE    = new Rope("Rope", "Useful for reaching ledges.");
    public static final Torch TORCH  = new Torch("Torch", "Lights dark rooms.");
}
