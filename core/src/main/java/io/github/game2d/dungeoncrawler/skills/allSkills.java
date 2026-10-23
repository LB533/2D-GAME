package io.github.game2d.dungeoncrawler.skills;


/** Catalog of every skill in the game; classes pick their starting skill from here. */
public class allSkills{
    public static final skill FIREBALL = new skill ("Fireball", 5, "Burns all enemies.", 10, skillType.ALL_ENEMY);
    public static final skill REGENERATION = new skill( "Regeneration", 3, "Restores your health", 5, skillType.SELF);
    public static final skill SWEEP = new skill("Sweep", 3, "Hits every enemy.", 4, skillType.ALL_ENEMY);
    public static final skill BACKSTAB = new skill("Backstab", 3, "An eternal reward for your enemies", 8, skillType.ENEMY);
}
