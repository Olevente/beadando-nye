
package hu.egyetem.rushhour.model;

/**
 * A Rush Hour játék egyik résztvevőjét reprezentálja.
 * Tárolja a játékos nevét, típusát és győzelmeinek számát.
 */
public final class Player {

    /** A játékos neve. */
    private final String name;

    /** A játékos típusa. */
    private final PlayerType type;

    /** A játékos eddigi győzelmeinek száma. */
    private int wins;

    /**
     * Létrehoz egy új játékost.
     *
     * @param playerName a játékos neve
     * @param playerType a játékos típusa
     */
    public Player(
            final String playerName,
            final PlayerType playerType) {

        if (playerName == null || playerName.isBlank()) {
            throw new IllegalArgumentException(
                    "A játékos neve nem lehet üres.");
        }

        if (playerType == null) {
            throw new IllegalArgumentException(
                    "A játékos típusa nem lehet null.");
        }

        this.name = playerName.trim();
        this.type = playerType;
        this.wins = 0;
    }

    /**
     * Visszaadja a játékos nevét.
     *
     * @return a játékos neve
     */
    public String getName() {
        return name;
    }

    /**
     * Visszaadja a játékos típusát.
     *
     * @return a játékos típusa
     */
    public PlayerType getType() {
        return type;
    }

    /**
     * Visszaadja a győzelmek számát.
     *
     * @return a győzelmek száma
     */
    public int getWins() {
        return wins;
    }

    /**
     * Növeli a játékos győzelmeinek számát eggyel.
     */
    public void recordWin() {
        wins++;
    }
    /**
     * Visszaállítja a játékos győzelmeinek számát.
     *
     * @param savedWins a visszaállítandó győzelmek száma
     */
    public void restoreWins(final int savedWins) {
        if (savedWins < 0) {
            throw new IllegalArgumentException(
                    "A győzelmek száma nem lehet negatív.");
        }

        wins = savedWins;
    }
}
