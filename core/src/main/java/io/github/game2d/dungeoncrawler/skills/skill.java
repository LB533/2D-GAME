package io.github.game2d.dungeoncrawler.skills;

/**
 * A skill the player can use in battle, costing magick.
 * <p>
 * {@code amount} is damage for {@code ENEMY} and {@code ALL_ENEMY} skills and healing for {@code SELF} skills.
 */
public class skill {
    private String name;
    private int cost;
    private String description;
    private int amount;
    private skillType type;
    public skill (String name, int cost, String description, int amount, skillType type) {
        this.name = name;
        this.cost = cost;
        this.description = description;
        this.amount = amount;
        this.type = type;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public int getCost() {return cost;}

    public int getAmount() {return amount;}

    public skillType getType() {return type;}
}
