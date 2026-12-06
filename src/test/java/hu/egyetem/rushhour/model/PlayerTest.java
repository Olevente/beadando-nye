
package hu.egyetem.rushhour.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PlayerTest {

    @Test
    void shouldCreateHumanPlayer() {
        Player player = new Player("Levi", PlayerType.HUMAN);

        assertEquals("Levi", player.getName());
        assertEquals(PlayerType.HUMAN, player.getType());
        assertEquals(0, player.getWins());
    }

    @Test
    void shouldCreateComputerPlayer() {
        Player player = new Player("Gép", PlayerType.COMPUTER);

        assertEquals("Gép", player.getName());
        assertEquals(PlayerType.COMPUTER, player.getType());
    }

    @Test
    void shouldTrimPlayerName() {
        Player player = new Player("  Levi  ", PlayerType.HUMAN);

        assertEquals("Levi", player.getName());
    }

    @Test
    void shouldRejectEmptyName() {
        assertThrows(IllegalArgumentException.class,
                () -> new Player("", PlayerType.HUMAN));
    }

    @Test
    void shouldRejectNullName() {
        assertThrows(IllegalArgumentException.class,
                () -> new Player(null, PlayerType.HUMAN));
    }

    @Test
    void shouldRejectNullType() {
        assertThrows(IllegalArgumentException.class,
                () -> new Player("Levi", null));
    }

    @Test
    void shouldIncrementWins() {
        Player player = new Player("Levi", PlayerType.HUMAN);

        player.recordWin();
        player.recordWin();

        assertEquals(2, player.getWins());
    }
}
