package io.github.game2d.dungeoncrawler;

import static org.junit.jupiter.api.Assertions.*;

import io.github.game2d.dungeoncrawler.events.All_Battles;
import io.github.game2d.dungeoncrawler.events.BattleDefinition;
import io.github.game2d.dungeoncrawler.events.requirement.hasItem;
import io.github.game2d.dungeoncrawler.items.All_Items;
import io.github.game2d.dungeoncrawler.items.Item;
import org.junit.jupiter.api.Test;

/** Sanity tests for the item catalog, the battle catalog and the hasItem requirement. */
class CatalogsTest {

    // ---------- All_Items ----------

    @Test
    void gearAndToolsHaveNames() {
        Item[] named = {
            All_Items.woodenClub(), All_Items.rustyDagger(), All_Items.ironSword(),
            All_Items.steelAxe(), All_Items.apprenticeStaff(),
            All_Items.leatherArmor(), All_Items.chainmail(), All_Items.plateArmor(),
            All_Items.woodenShield(), All_Items.ironShield(),
            All_Items.ironKey(), All_Items.rope(), All_Items.torch()
        };
        for (Item item : named) {
            assertNotNull(item);
            assertNotNull(item.getName());
            assertFalse(item.getName().isEmpty());
        }
    }

    @Test
    void potionsAreBuilt() {
        assertNotNull(All_Items.smallHealingPotion());
        assertNotNull(All_Items.largeHealingPotion());
        assertNotNull(All_Items.weakPoisonPotion());
        assertNotNull(All_Items.strongPoisonPotion());
    }

    @Test
    void everyCallBuildsANewObject() {
        assertNotSame(All_Items.ironSword(), All_Items.ironSword());
        assertNotSame(All_Items.torch(), All_Items.torch());
        assertNotSame(All_Items.smallHealingPotion(), All_Items.smallHealingPotion());
    }

    // ---------- All_Battles ----------

    @Test
    void knownBattleExists() {
        BattleDefinition battle = All_Battles.get("goblin_ambush");

        assertNotNull(battle);
        assertEquals("goblin_ambush", battle.getbattleId());
    }

    @Test
    void battleGoldRewardIsNotNegative() {
        assertTrue(All_Battles.get("goblin_ambush").getGoldReward() >= 0);
    }

    // ---------- hasItem ----------

    @Test
    void hasItemMatchesByName() {
        Item torch = All_Items.torch();
        hasItem requirement = new hasItem(torch.getName());

        assertTrue(requirement.itemTest(torch));
    }

    @Test
    void hasItemRejectsOtherItems() {
        hasItem requirement = new hasItem(All_Items.torch().getName());

        assertFalse(requirement.itemTest(All_Items.rope()));
    }

    @Test
    void hasItemDescribesWhatItNeeds() {
        hasItem requirement = new hasItem("Torch");

        assertEquals("Requires: Torch", requirement.describe());
    }
}
