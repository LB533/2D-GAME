package io.github.game2d.dungeoncrawler.items;

/** Catalog of every item, one factory method per item. Each call returns a new object. */
public final class All_Items {

    private All_Items() { }

    // ---------- weapons (damage) ----------
    public static Weapon woodenClub() {
        return new Weapon("Wooden Club", "A crude club. Better than bare hands.", 2);
    }

    public static Weapon rustyDagger() {
        return new Weapon("Rusty Dagger", "Quick and cheap, but dull.", 3);
    }

    public static Weapon ironSword() {
        return new Weapon("Iron Sword", "A reliable blade.", 5);
    }

    public static Weapon steelAxe() {
        return new Weapon("Steel Axe", "Heavy and brutal.", 7);
    }

    public static Weapon apprenticeStaff() {
        return new Weapon("Apprentice Staff", "A carved staff humming faintly.", 4);
    }

    // ---------- armor (defense) ----------
    public static Armor leatherArmor() {
        return new Armor("Leather Armor", "Light and quiet.", 2);
    }

    public static Armor chainmail() {
        return new Armor("Chainmail", "Rings of iron. Rattles a lot.", 4);
    }

    public static Armor plateArmor() {
        return new Armor("Plate Armor", "Heavy steel plates.", 6);
    }

    // ---------- shields (defense) ----------
    public static Shield woodenShield() {
        return new Shield("Wooden Shield", "Splintered but sturdy enough.", 1);
    }

    public static Shield ironShield() {
        return new Shield("Iron Shield", "Dented from many battles.", 3);
    }

    // ---------- potions (type, amount) ----------
    public static Potion smallHealingPotion() {
        return new Potion(PotionType.HEALING, 15);
    }

    public static Potion largeHealingPotion() {
        return new Potion(PotionType.HEALING, 40);
    }

    public static Potion weakPoisonPotion() {
        return new Potion(PotionType.POISON, 5);
    }

    public static Potion strongPoisonPotion() {
        return new Potion(PotionType.POISON, 12);
    }

    // ---------- utility ----------
    public static Key ironKey() {
        return new Key("Iron Key", "Opens an old iron door.");
    }

    public static Rope rope() {
        return new Rope("Rope", "Useful for reaching ledges.");
    }

    public static Torch torch() {
        return new Torch("Torch", "Lights dark rooms.");
    }
}
