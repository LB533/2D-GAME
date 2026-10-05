package io.github.game2d.dungeoncrawler.skills;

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
