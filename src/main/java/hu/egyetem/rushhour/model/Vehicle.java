
package hu.egyetem.rushhour.model;

/**
 * A Rush Hour játéktáblán szereplő járművet reprezentálja.
 * A jármű adatai létrehozás után nem módosíthatók.
 */
public final class Vehicle {

    /** A jármű egyedi azonosítója. */
    private final char id;

    /** A jármű hossza mezőkben mérve. */
    private final int length;

    /** Megadja, hogy a jármű vízszintes helyzetű-e. */
    private final boolean horizontal;

    /** A jármű kezdőpontjának sor koordinátája. */
    private final int row;

    /** A jármű kezdőpontjának oszlop koordinátája. */
    private final int column;

    /**
     * Létrehoz egy új járművet.
     *
     * @param vehicleId a jármű azonosítója
     * @param vehicleLength a jármű hossza
     * @param isHorizontal vízszintes elhelyezkedés esetén igaz
     * @param startRow a kezdő sor koordinátája
     * @param startColumn a kezdő oszlop koordinátája
     */
    public Vehicle(
            final char vehicleId,
            final int vehicleLength,
            final boolean isHorizontal,
            final int startRow,
            final int startColumn) {

        if (!Character.isLetter(vehicleId)) {
            throw new IllegalArgumentException(
                    "A jármű azonosítója betű kell legyen.");
        }

        if (vehicleLength < 2) {
            throw new IllegalArgumentException(
                    "A jármű hossza legalább 2 mező.");
        }

        if (startRow < 0 || startColumn < 0) {
            throw new IllegalArgumentException(
                    "A pozíció nem lehet negatív.");
        }

        this.id = Character.toUpperCase(vehicleId);
        this.length = vehicleLength;
        this.horizontal = isHorizontal;
        this.row = startRow;
        this.column = startColumn;
    }

    /**
     * Visszaadja a jármű azonosítóját.
     *
     * @return a jármű azonosítója
     */
    public char getId() {
        return id;
    }

    /**
     * Visszaadja a jármű hosszát.
     *
     * @return a jármű hossza mezőkben
     */
    public int getLength() {
        return length;
    }

    /**
     * Megadja, hogy a jármű vízszintes-e.
     *
     * @return igaz, ha a jármű vízszintes
     */
    public boolean isHorizontal() {
        return horizontal;
    }

    /**
     * Visszaadja a jármű sor koordinátáját.
     *
     * @return a sor koordinátája
     */
    public int getRow() {
        return row;
    }

    /**
     * Visszaadja a jármű oszlop koordinátáját.
     *
     * @return az oszlop koordinátája
     */
    public int getColumn() {
        return column;
    }

    /**
     * Új járműpéldányt készít az új pozícióban.
     *
     * @param targetRow az új sor koordinátája
     * @param targetColumn az új oszlop koordinátája
     * @return az új pozícióban lévő jármű
     */
    public Vehicle moveTo(
            final int targetRow,
            final int targetColumn) {

        return new Vehicle(
                id,
                length,
                horizontal,
                targetRow,
                targetColumn);
    }
}
