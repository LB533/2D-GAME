package io.github.game2d.dungeoncrawler.entities;

import io.github.game2d.dungeoncrawler.inventory.Inventory;
import io.github.game2d.dungeoncrawler.items.*;
import io.github.game2d.dungeoncrawler.skills.skill;

import java.util.ArrayList;
import java.util.List;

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

    @Override
    public int getAttack() {
        int bonus = 0;
        if (weapon != null) {
            bonus = weapon.getDamage();
        }
        return attack + bonus;
    }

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

    public void takeDamage(int amount) {
        health = Math.max(0, health - amount);
    }

    public void spendMagick(int cost) { magick = (magick - cost); }

    public void addGold(int amount) { gold = (gold + amount) ; }

    public int getGold() { return gold ;}

    public boolean isAlive() {
        return health > 0;
    }

    public void healDamage(int amount) {
        if (!isAlive()) return;
        health = Math.max(0, health + amount);
        if (health > maxHealth){
            health = maxHealth;
        }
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

    public void equipWeapon (Weapon weapon) {
        if (!inventory.containsItem(weapon)) return;
        unequipWeapon();
        this.weapon = weapon;
        inventory.removeItem(weapon);
    }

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
