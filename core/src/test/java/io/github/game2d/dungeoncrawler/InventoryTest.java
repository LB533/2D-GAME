package io.github.game2d.dungeoncrawler;

import static org.junit.jupiter.api.Assertions.*;

import io.github.game2d.dungeoncrawler.inventory.Inventory;
import io.github.game2d.dungeoncrawler.items.All_Items;
import io.github.game2d.dungeoncrawler.items.Item;
import org.junit.jupiter.api.Test;

class InventoryTest {

    @Test
    void startsEmpty() {
        assertTrue(new Inventory().getItems().isEmpty());
    }

    @Test
    void addThenContains() {
        Inventory inventory = new Inventory();
        Item club = All_Items.woodenClub();

        inventory.addItem(club);

        assertTrue(inventory.containsItem(club));
        assertEquals(1, inventory.getItems().size());
    }

    @Test
    void removeTakesItemOut() {
        Inventory inventory = new Inventory();
        Item club = All_Items.woodenClub();
        inventory.addItem(club);

        inventory.removeItem(club);

        assertFalse(inventory.containsItem(club));
    }

    @Test
    void catalogBuildsANewObjectEveryTime() {
        assertNotSame(All_Items.woodenClub(), All_Items.woodenClub());
    }

    @Test
    void removingOneCopyKeepsTheOther() {
        Inventory inventory = new Inventory();
        Item first = All_Items.woodenClub();
        Item second = All_Items.woodenClub();
        inventory.addItem(first);
        inventory.addItem(second);

        inventory.removeItem(first);

        assertFalse(inventory.containsItem(first));
        assertTrue(inventory.containsItem(second));
    }
}
