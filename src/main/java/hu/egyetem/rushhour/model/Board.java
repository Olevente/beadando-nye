
package hu.egyetem.rushhour.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * A Rush Hour játék játéktábláját reprezentálja.
 * Kezeli a járművek elhelyezését és mozgatását.
 */
public final class Board {

    /** A tábla sorainak száma. */
    private final int rows;

    /** A tábla oszlopainak száma. */
    private final int columns;

    /** A táblán lévő járművek. */
    private final Map<Character, Vehicle> vehicles;

    /** A játékosokhoz tartozó céljárművek. */
    private final Map<PlayerType, Character> targetVehicles;

    /**
     * Négyzetes játéktáblát hoz létre.
     *
     * @param boardSize a tábla mérete
     */
    public Board(final int boardSize) {
        this(boardSize, boardSize);
    }

    /**
     * Téglalap alakú játéktáblát hoz létre.
     *
     * @param rowCount a sorok száma
     * @param columnCount az oszlopok száma
     */
    public Board(final int rowCount, final int columnCount) {
        if (rowCount <= 0 || columnCount <= 0) {
            throw new IllegalArgumentException(
                    "A tábla méretei pozitívak kell legyenek.");
        }

        this.rows = rowCount;
        this.columns = columnCount;
        this.vehicles = new LinkedHashMap<>();
        this.targetVehicles = new EnumMap<>(PlayerType.class);
    }

    /**
     * Visszaadja a sorok számát.
     *
     * @return a sorok száma
     */
    public int getRows() {
        return rows;
    }

    /**
     * Visszaadja az oszlopok számát.
     *
     * @return az oszlopok száma
     */
    public int getColumns() {
        return columns;
    }

    /**
     * Visszaadja a tábla méretét.
     *
     * @return a sorok száma
     */
    public int getSize() {
        return rows;
    }

    /**
     * Visszaadja az emberi játékos céljárművét.
     *
     * @return a céljármű azonosítója
     */
    public Optional<Character> getTargetVehicleId() {
        return getTargetVehicleId(PlayerType.HUMAN);
    }

    /**
     * Visszaadja az adott játékos céljárművét.
     *
     * @param playerType a játékos típusa
     * @return a céljármű azonosítója
     */
    public Optional<Character> getTargetVehicleId(
            final PlayerType playerType) {
        return Optional.ofNullable(targetVehicles.get(playerType));
    }

    /**
     * Visszaadja a táblán található járműveket.
     *
     * @return a járművek nem módosítható listája
     */
    public List<Vehicle> getVehicles() {
        return Collections.unmodifiableList(
                new ArrayList<>(vehicles.values()));
    }

    /**
     * Megkeres egy járművet az azonosítója alapján.
     *
     * @param vehicleId a keresett jármű azonosítója
     * @return a jármű, ha megtalálható
     */
    public Optional<Vehicle> getVehicle(final char vehicleId) {
        return Optional.ofNullable(
                vehicles.get(Character.toUpperCase(vehicleId)));
    }

    /**
     * Beállítja az emberi játékos céljárművét.
     *
     * @param vehicleId a céljármű azonosítója
     */
    public void setTargetVehicle(final char vehicleId) {
        setTargetVehicle(PlayerType.HUMAN, vehicleId);
    }

    /**
     * Beállítja az adott játékos céljárművét.
     *
     * @param playerType a játékos típusa
     * @param vehicleId a céljármű azonosítója
     */
    public void setTargetVehicle(
            final PlayerType playerType,
            final char vehicleId) {

        if (playerType == null) {
            throw new IllegalArgumentException(
                    "A játékos típusa nem lehet null.");
        }

        char id = Character.toUpperCase(vehicleId);

        if (!vehicles.containsKey(id)) {
            throw new IllegalArgumentException(
                    "A céljármű nem található a táblán.");
        }

        Vehicle vehicle = vehicles.get(id);

        if (!vehicle.isHorizontal()) {
            throw new IllegalArgumentException(
                    "A céljárműnek vízszintesnek kell lennie.");
        }

        for (Map.Entry<PlayerType, Character> entry
                : targetVehicles.entrySet()) {
            if (entry.getValue() == id
                    && entry.getKey() != playerType) {
                throw new IllegalArgumentException(
                        "A jármű már másik játékos céljárműve.");
            }
        }

        targetVehicles.put(playerType, id);
    }

    /**
     * Ellenőrzi, hogy az emberi játékos céljárműve elérte-e a kijáratot.
     *
     * @return igaz, ha elérte a jobb oldali kijáratot
     */
    public boolean isTargetAtExit() {
        return isTargetAtExit(PlayerType.HUMAN);
    }

    /**
     * Ellenőrzi, hogy az adott játékos céljárműve elérte-e a kijáratot.
     *
     * @param playerType a játékos típusa
     * @return igaz, ha elérte a saját kijáratát
     */
    public boolean isTargetAtExit(final PlayerType playerType) {
        if (playerType == null) {
            return false;
        }

        Character targetId = targetVehicles.get(playerType);

        if (targetId == null) {
            return false;
        }

        Vehicle target = vehicles.get(targetId);

        if (playerType == PlayerType.HUMAN) {
            return target.getColumn() + target.getLength() == columns;
        }

        return target.getColumn() == 0;
    }

    /**
     * Eltávolítja az emberi játékos céljárművét.
     */
    public void removeTargetVehicle() {
        removeTargetVehicle(PlayerType.HUMAN);
    }

    /**
     * Eltávolítja az adott játékos céljárművét.
     *
     * @param playerType a játékos típusa
     */
    public void removeTargetVehicle(final PlayerType playerType) {
        if (playerType != null) {
            Character targetId = targetVehicles.remove(playerType);

            if (targetId != null) {
                vehicles.remove(targetId);
            }
        }
    }

    /**
     * Hozzáad egy járművet a táblához.
     *
     * @param vehicle a hozzáadandó jármű
     */
    public void addVehicle(final Vehicle vehicle) {
        if (vehicle == null) {
            throw new IllegalArgumentException(
                    "A jármű nem lehet null.");
        }

        if (vehicles.containsKey(vehicle.getId())) {
            throw new IllegalArgumentException(
                    "Már létezik ilyen azonosítójú jármű.");
        }

        if (!isInsideBoard(vehicle)) {
            throw new IllegalArgumentException(
                    "A jármű kilóg a tábláról.");
        }

        if (overlapsAny(vehicle, null)) {
            throw new IllegalArgumentException(
                    "A jármű ütközik egy másik járművel.");
        }

        vehicles.put(vehicle.getId(), vehicle);
    }

    /**
     * Megpróbálja elmozdítani a járművet a saját tengelye mentén.
     * Minden köztes mezőnek szabadnak kell lennie.
     *
     * @param vehicleId a mozgatandó jármű azonosítója
     * @param distance az elmozdulás mezőkben, előjelesen
     * @return igaz, ha a mozgatás sikeres volt
     */
    public boolean moveVehicle(
            final char vehicleId,
            final int distance) {

        if (!canMoveVehicle(vehicleId, distance)) {
            return false;
        }

        Vehicle vehicle = vehicles.get(Character.toUpperCase(vehicleId));
        int newRow = vehicle.getRow();
        int newColumn = vehicle.getColumn();
        if (vehicle.isHorizontal()) {
            newColumn += distance;
        } else {
            newRow += distance;
        }
        vehicles.put(vehicle.getId(), vehicle.moveTo(newRow, newColumn));
        return true;
    }

    /** Ellenőrzi a mozgatást a tábla módosítása nélkül.
     *
     * @param vehicleId járműazonosító
     * @param distance előjeles mezőszám
     * @return igaz, ha a teljes elmozdulás szabályos
     */
    public boolean canMoveVehicle(
            final char vehicleId,
            final int distance) {

        Vehicle vehicle = vehicles.get(
                Character.toUpperCase(vehicleId));

        if (vehicle == null || distance == 0) {
            return false;
        }

        int maxDistance = Math.max(rows, columns);

        if (Math.abs((long) distance) > maxDistance) {
            return false;
        }

        int direction = distance > 0 ? 1 : -1;
        int steps = Math.abs(distance);

        Vehicle movedVehicle = vehicle;

        for (int step = 1; step <= steps; step++) {
            int newRow = vehicle.getRow();
            int newColumn = vehicle.getColumn();

            if (vehicle.isHorizontal()) {
                newColumn += step * direction;
            } else {
                newRow += step * direction;
            }

            if (newRow < 0 || newColumn < 0) {
                return false;
            }

            movedVehicle = vehicle.moveTo(newRow, newColumn);

            if (!isInsideBoard(movedVehicle)
                    || overlapsAny(movedVehicle, vehicle.getId())) {
                return false;
            }
        }

        return true;
    }

    /**
     * Ellenőrzi, hogy a jármű teljes egészében a táblán belül van-e.
     *
     * @param vehicle az ellenőrizendő jármű
     * @return igaz, ha a jármű a táblán belül van
     */
    private boolean isInsideBoard(final Vehicle vehicle) {
        if (vehicle.getRow() >= rows
                || vehicle.getColumn() >= columns) {
            return false;
        }

        int endRow = vehicle.getRow()
                + (vehicle.isHorizontal()
                ? 0 : vehicle.getLength() - 1);

        int endColumn = vehicle.getColumn()
                + (vehicle.isHorizontal()
                ? vehicle.getLength() - 1 : 0);

        return endRow < rows && endColumn < columns;
    }

    /**
     * Ellenőrzi, hogy a jelölt jármű ütközik-e másik járművel.
     *
     * @param candidate az ellenőrizendő jármű
     * @param ignoredId a figyelmen kívül hagyandó azonosító
     * @return igaz, ha ütközés található
     */
    private boolean overlapsAny(
            final Vehicle candidate,
            final Character ignoredId) {

        for (Vehicle other : vehicles.values()) {
            if (ignoredId != null
                    && other.getId() == ignoredId) {
                continue;
            }

            if (overlaps(candidate, other)) {
                return true;
            }
        }

        return false;
    }

    /**
     * Megvizsgálja, hogy két jármű foglal-e közös mezőt.
     *
     * @param first az első jármű
     * @param second a második jármű
     * @return igaz, ha a két jármű átfedi egymást
     */
    private boolean overlaps(
            final Vehicle first,
            final Vehicle second) {

        for (int firstOffset = 0;
             firstOffset < first.getLength();
             firstOffset++) {

            int firstRow = first.getRow()
                    + (first.isHorizontal() ? 0 : firstOffset);

            int firstColumn = first.getColumn()
                    + (first.isHorizontal() ? firstOffset : 0);

            for (int secondOffset = 0;
                 secondOffset < second.getLength();
                 secondOffset++) {

                int secondRow = second.getRow()
                        + (second.isHorizontal() ? 0 : secondOffset);

                int secondColumn = second.getColumn()
                        + (second.isHorizontal() ? secondOffset : 0);

                if (firstRow == secondRow
                        && firstColumn == secondColumn) {
                    return true;
                }
            }
        }

        return false;
    }
}
