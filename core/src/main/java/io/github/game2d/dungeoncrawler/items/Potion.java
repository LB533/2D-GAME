package io.github.game2d.dungeoncrawler.items;

public class Potion extends Item {

    private PotionType type;
    private int amount;

    public Potion (PotionType type, int amount) {
        super("Unknown Potion", "You're unsure what it does");
        this.type = type;
        this.amount = amount;
    }

    public PotionType getType() {
        return type;
    }

    public int getAmount() {
        return amount;
    }
}
