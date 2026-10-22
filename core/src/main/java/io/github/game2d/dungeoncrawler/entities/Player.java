package io.github.game2d.dungeoncrawler.entities;

import io.github.game2d.dungeoncrawler.inventory.Inventory;
import io.github.game2d.dungeoncrawler.items.*;
import io.github.game2d.dungeoncrawler.skills.skill;

import java.util.ArrayList;
import java.util.List;

/**
 * The hero controlled by the person playing.
 * <p>
 * Holds the base stats, current health and magick, the chosen class name, learned skills,
 * three equipment slots (weapon, armor, shield), the bag of carried items and gold.
 * Attack and defense are <em>derived</em>: base stat plus the bonus of whatever is equipped.
 * Equipping moves an item out of the bag and unequipping puts it back, so no item is ever lost.
 */
public class Player implements Combatant{

    private float x;
    private float y;
    private String name;
    private int health;
    private int maxHealth;
    private int maxMagick;
    private int attack;
    private int defense;
    private int initiative;
    private int magick;
    private String playerClass;
    private List<skill> skills = new ArrayList<>();
    private Weapon weapon;
    private Armor armor;
    private Shield shield;
    private Inventory inventory = new Inventory();

    private int gold;



    public Player(float x, float y) {
        this.x = x;
        this.y = y;
    }

    /**
     * Sets the base stats and fills health and magick to their maximum.
     * Called by the class files ({@code Tank.applyStats}, etc.) when a game starts.
     *
     * @param name       display name, usually the class name
     * @param maxHealth  maximum and starting health
     * @param maxMagick  maximum and starting magick
     * @param attack     base attack, before weapon bonus
     * @param defense    base defense, before armor and shield bonus
     * @param initiative decides who acts first in a battle
     */
    public void PlayersetStats(
        String name,
        int maxHealth,
        int maxMagick,
        int attack,
        int defense,
        int initiative
        ) {

        this.name = name;
        this.maxHealth = maxHealth;
        this.maxMagick = maxMagick;
        this.health = maxHealth;
        this.attack = attack;
        this.defense = defense;
        this.initiative = initiative;
        this.magick = maxMagick;
    }
    @Override
    public String getName() {
        return name;
    }

    @Override
    public int getHealth() {
        return health;
    }

    public int getMaxHealth() {
        return maxHealth;
    }

    /** @return base attack plus the damage of the equipped weapon (if any) */
    @Override
    public int getAttack() {
        int bonus = 0;
        if (weapon != null) {
            bonus = weapon.getDamage();
        }
        return attack + bonus;
    }

    /** @return base defense plus the defense of the equipped armor and shield (if any) */
    @Override
    public int getDefense() {
        int bonus = 0;
        if (armor != null) bonus += armor.getArmorDefense();
        if (shield != null) bonus += shield.getShieldDefense();
        return defense + bonus;
    }

    @Override
    public int getInitiative() {
        return initiative;
    }


    public int getMagick() {
        return magick;
    }

    public int getMaxMagick() { return maxMagick; }

    public String getPlayerClass(){
        return playerClass;
    }

    public List<skill> getSkills() {
        return skills;
    }

    public Inventory getInventory() {return inventory; }

    public void addSkill(skill ability) { skills.add(ability); }

    public void setPlayerClass(String playerCLass){
        this.playerClass = playerCLass;
    }

    /**
     * Class-specific name for a potion. Mages recognise healing and poison, priests only healing,
     * assassins only poison; everyone else sees "Unknown Potion".
     *
     * @param potion the potion to name
     * @return the display name
     * @throws NullPointerException if no player class has been set yet
     */
    public String getPotionName(Potion potion) {

        if (playerClass.equals("Mage")) {
            if (potion.getType() == PotionType.HEALING) {
                return "Healing Potion";
            }

            if (potion.getType() == PotionType.POISON) {
                return "Poison Potion";
            }
        }

        if (playerClass.equals("Priest")) {
            if (potion.getType() == PotionType.HEALING) {
                return "Healing Potion";
            }
        }

        if (playerClass.equals("Assassin")) {
            if (potion.getType() == PotionType.POISON) {
                return "Poison Potion";
            }
        }

        return "Unknown Potion";
    }

    /**
     * Class-specific description of a potion, following the same rules as {@link #getPotionName}.
     *
     * @throws NullPointerException if no player class has been set yet
     */
    public String getPotionDescription(Potion potion) {

        if (playerClass.equals("Mage")) {

            if (potion.getType() == PotionType.HEALING) {
                return "Restores health.";
            }

            if (potion.getType() == PotionType.POISON) {
                return "Poisons people and monsters alike.";
            }
        }

        if (playerClass.equals("Priest")) {

            if (potion.getType() == PotionType.HEALING) {
                return "Restores health.";
            }
        }

        if (playerClass.equals("Assassin")) {

            if (potion.getType() == PotionType.POISON) {
                return "Deals damage.";
            }
        }

        return "You don't know what this potion does.";
    }

    /**
     * Drinks a potion from the bag. Healing potions restore health (up to the maximum),
     * poison potions deal damage. The potion is used up.
     *
     * @param potion the potion to drink
     * @return a message describing what happened, or "You don't have that potion." if it is not in the bag
     */
    public String drinkPotion(Potion potion) {
        if (!inventory.containsItem(potion)) {
            return "You don't have that potion.";
        }
        inventory.removeItem(potion);

        if (potion.getType() == PotionType.HEALING) {
            healDamage(potion.getAmount());
            return "You recover " + (potion.getAmount()) + " health.";
        } else {
            takeDamage(potion.getAmount());
            return "You feel sick. You lose " + potion.getAmount() + " health.";
        }
    }

    /** Lowers health by {@code amount}; health never drops below 0. */
    public void takeDamage(int amount) {
        health = Math.max(0, health - amount);
    }

    /** Subtracts {@code cost} from magick. Does not check for a negative result, callers must check first. */
    public void spendMagick(int cost) { magick = (magick - cost); }

    /** Adds gold by {@code amount}; */
    public void addGold(int amount) { gold = (gold + amount) ; }

    public int getGold() { return gold ;}

    /** @return true while health is above 0 */
    public boolean isAlive() {
        return health > 0;
    }

    /** Raises health by {@code amount}, capped at the maximum. Has no effect on a dead player. */
    public void healDamage(int amount) {
        if (!isAlive()) return;
        health = Math.max(0, health + amount);
        if (health > maxHealth){
            health = maxHealth;
        }
    }

    /** Recovers magick by {@code amount}, capped at the maximum. Has no effect on a dead player. */
    public void gainMagick(int amount) {
        if (!isAlive()) return;
        magick = Math.max(0, magick + amount);
        if (magick > maxMagick){
            magick = maxMagick;
        }
    }

    /** Adds attack by {@code amount} */
    public void bonusAttack(int amount) {
        if (!isAlive()) return;
        attack = Math.max(0, attack + amount);
    }

    /** Adds defense by {@code amount} */
    public void bonusDefense(int amount) {
        if (!isAlive()) return;
        defense = Math.max(0, defense + amount);
    }

    /** Adds initiative by {@code amount} */
    public void bonusInitiative (int amount) {
        if (!isAlive()) return;
        initiative = Math.max(0, initiative + amount);
    }

    public Armor getArmor() { return armor;}

    public Weapon getWeapon() { return weapon;}

    public Shield getShield() { return shield;}

    public void equipArmor (Armor armor) {
        if (!inventory.containsItem(armor)) return;
        unequipArmor();
        this.armor = armor;
        inventory.removeItem(armor);
    }

    public void unequipArmor () {
        if (armor == null) return;
        inventory.addItem(armor);
        this.armor = null;
    }

    /**
     * Equips a weapon from the bag. A weapon already equipped goes back to the bag.
     * Does nothing if the weapon is not in the bag. {@code equipArmor} and {@code equipShield}
     * work the same way for their slots.
     */
    public void equipWeapon (Weapon weapon) {
        if (!inventory.containsItem(weapon)) return;
        unequipWeapon();
        this.weapon = weapon;
        inventory.removeItem(weapon);
    }

    /** Moves the equipped weapon back to the bag. Does nothing if the slot is empty. */
    public void unequipWeapon () {
        if (weapon == null) return;
        inventory.addItem(weapon);
        this.weapon = null;
    }

    public void equipShield (Shield shield) {
        if (!inventory.containsItem(shield)) return;
        unequipShield();
        this.shield = shield;
        inventory.removeItem(shield);
    }


    public void unequipShield () {
        if (shield == null) return;
        inventory.addItem(shield);
        this.shield = null;
    }
}
