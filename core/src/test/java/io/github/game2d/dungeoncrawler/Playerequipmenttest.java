package io.github.game2d.dungeoncrawler;

import static org.junit.jupiter.api.Assertions.*;

import io.github.game2d.dungeoncrawler.entities.Player;
import io.github.game2d.dungeoncrawler.items.All_Items;
import io.github.game2d.dungeoncrawler.items.Armor;
import io.github.game2d.dungeoncrawler.items.Potion;
import io.github.game2d.dungeoncrawler.items.Weapon;
import org.junit.jupiter.api.Test;

class Playerequipmenttest {

    /** health 12, magick 6, attack 5, defense 4, initiative 4 */
    private Player tank() {
        Player player = new Player(0, 0);
        player.PlayersetStats("Tank", 12, 6, 5, 4, 4);
        player.setPlayerClass("Tank");
        return player;
    }

    // ---------- weapons ----------

    @Test
    void equippedWeaponAddsItsDamage() {
        Player player = tank();
        Weapon club = All_Items.woodenClub();      // damage 2
        player.getInventory().addItem(club);

        player.equipWeapon(club);

        assertSame(club, player.getWeapon());
        assertEquals(7, player.getAttack());
    }

    @Test
    void equippingMovesTheItemOutOfTheBag() {
        Player player = tank();
        Weapon club = All_Items.woodenClub();
        player.getInventory().addItem(club);

        player.equipWeapon(club);

        assertFalse(player.getInventory().containsItem(club));
    }

    @Test
    void cannotEquipSomethingYouDoNotOwn() {
        Player player = tank();

        player.equipWeapon(All_Items.ironSword());

        assertNull(player.getWeapon());
    }

    @Test
    void unequipReturnsTheItemToTheBag() {
        Player player = tank();
        Weapon club = All_Items.woodenClub();
        player.getInventory().addItem(club);
        player.equipWeapon(club);

        player.unequipWeapon();

        assertNull(player.getWeapon());
        assertTrue(player.getInventory().containsItem(club));
        assertEquals(5, player.getAttack());
    }

    /** Fails until equipWeapon puts the old weapon back in the bag (the item would be lost otherwise). */
    @Test
    void equippingASecondWeaponReturnsTheFirstToTheBag() {
        Player player = tank();
        Weapon club = All_Items.woodenClub();
        Weapon sword = All_Items.ironSword();
        player.getInventory().addItem(club);
        player.getInventory().addItem(sword);
        player.equipWeapon(club);

        player.equipWeapon(sword);

        assertSame(sword, player.getWeapon());
        assertTrue(player.getInventory().containsItem(club));
    }

    // ---------- armor ----------

    /** Fails until getDefense() uses 'defense' instead of 'attack'. */
    @Test
    void equippedArmorAddsToDefense() {
        Player player = tank();
        Armor leather = All_Items.leatherArmor();  // defense 2
        player.getInventory().addItem(leather);

        player.equipArmor(leather);

        assertEquals(6, player.getDefense());
    }

    // ---------- potions ----------

    @Test
    void healingPotionHealsAndIsConsumed() {
        Player player = tank();
        Potion potion = All_Items.smallHealingPotion();   // heals 15
        player.getInventory().addItem(potion);
        player.takeDamage(8);

        player.drinkPotion(potion);

        assertEquals(12, player.getHealth());              // capped at max health
        assertFalse(player.getInventory().containsItem(potion));
    }

    @Test
    void poisonPotionHurts() {
        Player player = tank();
        Potion potion = All_Items.weakPoisonPotion();     // 5 damage
        player.getInventory().addItem(potion);

        player.drinkPotion(potion);

        assertEquals(7, player.getHealth());
    }

    @Test
    void cannotDrinkAPotionYouDoNotOwn() {
        Player player = tank();

        player.drinkPotion(All_Items.smallHealingPotion());

        assertEquals(12, player.getHealth());
    }

    @Test
    void potionNamesDependOnTheClass() {
        Player mage = new Player(0, 0);
        mage.PlayersetStats("Mage", 6, 10, 2, 2, 2);
        mage.setPlayerClass("Mage");

        assertEquals("Healing Potion", mage.getPotionName(All_Items.smallHealingPotion()));
        assertEquals("Unknown Potion", tank().getPotionName(All_Items.smallHealingPotion()));
    }
}
