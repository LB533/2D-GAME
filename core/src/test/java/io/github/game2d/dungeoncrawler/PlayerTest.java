package io.github.game2d.dungeoncrawler;

import static org.junit.jupiter.api.Assertions.*;

import io.github.game2d.dungeoncrawler.entities.Player;
import io.github.game2d.dungeoncrawler.items.All_Items;
import io.github.game2d.dungeoncrawler.items.Armor;
import io.github.game2d.dungeoncrawler.items.Potion;
import io.github.game2d.dungeoncrawler.items.Shield;
import io.github.game2d.dungeoncrawler.items.Weapon;
import io.github.game2d.dungeoncrawler.skills.allSkills;
import org.junit.jupiter.api.Test;

class PlayerTest {

    /** name Hero, health 20, magick 10, attack 5, defense 4, initiative 3 */
    private Player hero(String playerClass) {
        Player p = new Player(0, 0);
        p.PlayersetStats("Hero", 20, 10, 5, 4, 3);
        p.setPlayerClass(playerClass);
        return p;
    }

    // ---------- basic stats ----------

    @Test
    void statsAreStoredAndStartFull() {
        Player p = hero("Tank");

        assertEquals("Hero", p.getName());
        assertEquals(20, p.getHealth());
        assertEquals(20, p.getMaxHealth());
        assertEquals(10, p.getMagick());
        assertEquals(10, p.getMaxMagick());
        assertEquals(3, p.getInitiative());
    }

    @Test
    void damageNeverGoesBelowZeroAndKills() {
        Player p = hero("Tank");

        p.takeDamage(999);

        assertEquals(0, p.getHealth());
        assertFalse(p.isAlive());
    }

    @Test
    void healingStopsAtMaxHealth() {
        Player p = hero("Tank");
        p.takeDamage(5);

        p.healDamage(100);

        assertEquals(20, p.getHealth());
    }

    @Test
    void deadPlayersCannotBeHealed() {
        Player p = hero("Tank");
        p.takeDamage(999);

        p.healDamage(10);

        assertEquals(0, p.getHealth());
        assertFalse(p.isAlive());
    }

    @Test
    void spendingMagickLowersIt() {
        Player p = hero("Mage");

        p.spendMagick(4);

        assertEquals(6, p.getMagick());
    }

    @Test
    void goldAccumulates() {
        Player p = hero("Tank");

        p.addGold(10);
        p.addGold(5);

        assertEquals(15, p.getGold());
    }

    @Test
    void skillsCanBeAdded() {
        Player p = hero("Tank");
        assertTrue(p.getSkills().isEmpty());

        p.addSkill(allSkills.SWEEP);

        assertEquals(1, p.getSkills().size());
    }

    // ---------- equipment ----------

    @Test
    void weaponSwapReturnsTheOldWeaponToTheBag() {
        Player p = hero("Tank");
        Weapon club = All_Items.woodenClub();
        Weapon sword = All_Items.ironSword();
        p.getInventory().addItem(club);
        p.getInventory().addItem(sword);
        p.equipWeapon(club);

        p.equipWeapon(sword);

        assertSame(sword, p.getWeapon());
        assertTrue(p.getInventory().containsItem(club));
        assertEquals(10, p.getAttack());
    }

    @Test
    void armorAddsToDefenseAndCanBeRemoved() {
        Player p = hero("Tank");
        Armor armor = All_Items.chainmail();      // defense 4
        p.getInventory().addItem(armor);

        p.equipArmor(armor);
        assertSame(armor, p.getArmor());
        assertEquals(8, p.getDefense());
        assertFalse(p.getInventory().containsItem(armor));

        p.unequipArmor();
        assertNull(p.getArmor());
        assertEquals(4, p.getDefense());
        assertTrue(p.getInventory().containsItem(armor));
    }

    @Test
    void shieldAddsToDefenseAndCanBeRemoved() {
        Player p = hero("Tank");
        Shield shield = All_Items.woodenShield(); // defense 1
        p.getInventory().addItem(shield);

        p.equipShield(shield);
        assertSame(shield, p.getShield());
        assertEquals(5, p.getDefense());

        p.unequipShield();
        assertNull(p.getShield());
        assertTrue(p.getInventory().containsItem(shield));
    }

    @Test
    void armorAndShieldStack() {
        Player p = hero("Tank");
        Armor armor = All_Items.leatherArmor();   // 2
        Shield shield = All_Items.ironShield();   // 3
        p.getInventory().addItem(armor);
        p.getInventory().addItem(shield);

        p.equipArmor(armor);
        p.equipShield(shield);

        assertEquals(9, p.getDefense());
    }

    @Test
    void swappingArmorAndShieldKeepsTheOldOnes() {
        Player p = hero("Tank");
        Armor leather = All_Items.leatherArmor();
        Armor plate = All_Items.plateArmor();
        Shield wood = All_Items.woodenShield();
        Shield iron = All_Items.ironShield();
        p.getInventory().addItem(leather);
        p.getInventory().addItem(plate);
        p.getInventory().addItem(wood);
        p.getInventory().addItem(iron);
        p.equipArmor(leather);
        p.equipShield(wood);

        p.equipArmor(plate);
        p.equipShield(iron);

        assertSame(plate, p.getArmor());
        assertSame(iron, p.getShield());
        assertTrue(p.getInventory().containsItem(leather));
        assertTrue(p.getInventory().containsItem(wood));
    }

    @Test
    void cannotEquipArmorOrShieldYouDoNotOwn() {
        Player p = hero("Tank");

        p.equipArmor(All_Items.plateArmor());
        p.equipShield(All_Items.ironShield());

        assertNull(p.getArmor());
        assertNull(p.getShield());
    }

    @Test
    void unequippingEmptySlotsDoesNothing() {
        Player p = hero("Tank");

        p.unequipWeapon();
        p.unequipArmor();
        p.unequipShield();

        assertTrue(p.getInventory().getItems().isEmpty());
    }

    // ---------- potions ----------

    @Test
    void healingPotionMessageAndEffect() {
        Player p = hero("Tank");
        Potion potion = All_Items.smallHealingPotion();
        p.getInventory().addItem(potion);
        p.takeDamage(10);

        String message = p.drinkPotion(potion);

        assertEquals("You recover 15 health.", message);
        assertEquals(20, p.getHealth());
        assertFalse(p.getInventory().containsItem(potion));
    }

    @Test
    void poisonPotionMessageAndEffect() {
        Player p = hero("Tank");
        Potion potion = All_Items.weakPoisonPotion();
        p.getInventory().addItem(potion);

        String message = p.drinkPotion(potion);

        assertEquals("You feel sick. You lose 5 health.", message);
        assertEquals(15, p.getHealth());
    }

    @Test
    void drinkingAPotionYouDoNotHaveSaysSo() {
        Player p = hero("Tank");

        assertEquals("You don't have that potion.", p.drinkPotion(All_Items.smallHealingPotion()));
        assertEquals(20, p.getHealth());
    }

    @Test
    void potionNamesPerClass() {
        Potion heal = All_Items.smallHealingPotion();
        Potion poison = All_Items.weakPoisonPotion();

        assertEquals("Healing Potion", hero("Mage").getPotionName(heal));
        assertEquals("Poison Potion", hero("Mage").getPotionName(poison));
        assertEquals("Healing Potion", hero("Priest").getPotionName(heal));
        assertEquals("Unknown Potion", hero("Priest").getPotionName(poison));
        assertEquals("Poison Potion", hero("Assassin").getPotionName(poison));
        assertEquals("Unknown Potion", hero("Assassin").getPotionName(heal));
        assertEquals("Unknown Potion", hero("Tank").getPotionName(heal));
    }

    @Test
    void potionDescriptionsPerClass() {
        Potion heal = All_Items.smallHealingPotion();
        Potion poison = All_Items.weakPoisonPotion();
        String unknown = "You don't know what this potion does.";

        assertEquals("Restores health.", hero("Mage").getPotionDescription(heal));
        assertEquals("Poisons people and monsters alike.", hero("Mage").getPotionDescription(poison));
        assertEquals("Restores health.", hero("Priest").getPotionDescription(heal));
        assertEquals(unknown, hero("Priest").getPotionDescription(poison));
        assertEquals("Deals damage.", hero("Assassin").getPotionDescription(poison));
        assertEquals(unknown, hero("Assassin").getPotionDescription(heal));
        assertEquals(unknown, hero("Thief").getPotionDescription(heal));
    }
}
