package hu.egyetem.rushhour.model;

/**
 * A játéktáblán szereplő járművet mutatja.
 */

public class Vehicle {
    private final char id;
    private final int length;
    private final boolean horizontal;
    private final int row;
    private final int column;

    public Vehicle(
            char id,
            int length,
            boolean horizontal,
            int row,
            int column) {
        if (!Character.isLetter(id)) {
            throw new IllegalArgumentException(
                    "A jármű azonosítója betű kell, hogy legyen.");

        }
        if (length < 2) {
            throw new IllegalArgumentException(
                    "A jármű hossza legalább 2 mező.");

        }
        if (row < 0 || column < 0) {
            throw new IllegalArgumentException(
                    "A pozíció nem lehet negatív.");

        }

        this.id = Character.toUpperCase(id);
        this.length = length;
        this.horizontal = horizontal;
        this.row = row;
        this.column = column;
    }
    public char getId() {
        return id;
    }

    public int getLength() {
        return length;
    }
    public boolean isHorizontal() {
        return horizontal;
    }

    public int getRow() {
        return row;
    }

    public int getColumn() {
        return column;
    }
    /**
     * Új járműpéldányt készít az új pozícióban.
     */
    public Vehicle moveTo(int newRow, int newColumn) {
        return new Vehicle(id, length, horizontal, newRow, newColumn);
    }
}
