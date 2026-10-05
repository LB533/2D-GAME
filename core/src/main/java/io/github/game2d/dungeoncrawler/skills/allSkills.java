package io.github.game2d.dungeoncrawler.skills;



public class allSkills{
    public static final skill FIREBALL = new skill ("Fireball", 5, "Burns one enemy.", 12, skillType.ENEMY);
    public static final skill HEAL = new skill("Heal", 4, "Restores an ally's health.", 15, skillType.ALLY);
    public static final skill REGENERATION = new skill( "Regeneration", 3, "Restores your health", 10, skillType.SELF);
    public static final skill SWEEP = new skill("Sweep", 6, "Hits every enemy.", 6, skillType.ALL_ENEMY);
    public static final skill BACKSTAB = new skill("Backstab", 7, "An eternal reward for your enemies", 10, skillType.ENEMY);
}
