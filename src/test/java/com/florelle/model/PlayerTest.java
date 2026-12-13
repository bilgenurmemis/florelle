package com.florelle.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PlayerTest {

    @Test
    void newPlayerStartsWithCoinsAndTulipSeeds() {
        Player player = new Player("bilge", "hash");

        assertEquals(100, player.getCoins());
        assertEquals(3, player.getSeeds().get(1));
        assertEquals(1, player.getLevel());
    }

    @Test
    void cannotSpendMoreCoinsThanOwned() {
        Player player = new Player("bilge", "hash");

        assertFalse(player.spendCoins(101));
        assertEquals(100, player.getCoins());
    }

    @Test
    void levelGoesUpEveryHundredXp() {
        Player player = new Player("bilge", "hash");
        player.addXp(250);

        assertEquals(3, player.getLevel());
        assertEquals(50, player.getXpToNextLevel());
    }

    @Test
    void gardenStopsGrowingAtMaximumCapacity() {
        Player player = new Player("bilge", "hash");
        for (int i = 0; i < 10; i++) {
            player.expandGarden();
        }

        assertEquals(Player.MAX_GARDEN_CAPACITY, player.getGardenCapacity());
    }
}
