
package hu.egyetem.rushhour.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * A Rush Hour játék játéktábláját reprezentálja.
 * Kezeli a járművek elhelyezését és mozgatását.
 */
public final class Board {
    /** A tábla mérete. */
    private final int size;
    /** A táblán lévő járművek. */
    private final Map<Character, Vehicle> vehicles;

    /** A céljármű azonosítója. */
    private Character targetVehicleId;

    /** Létrehoz egy új játéktáblát.
     * @param boardSize a tábla mérete
     */
    public Board(final int boardSize) {
        if (boardSize <= 0) {
            throw new IllegalArgumentException(
                    "A tábla mérete pozitív kell legyen.");
        }

        this.size = boardSize;
        this.vehicles = new LinkedHashMap<>();
    }

    /**
     * Visszaadja a tábla méretét.
     *
     * @return a tábla oldalának mérete
     */
    public int getSize() {
        return size;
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
     * Beállítja a céljárművet.
     *
     * @param vehicleId a céljármű azonosítója
     */
    public void setTargetVehicle(final char vehicleId) {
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

        targetVehicleId = id;
    }
    /**
     * @return true, ha a céljármű elérte a kijáratot
     */
    public boolean isTargetAtExit() {
        if (targetVehicleId == null) {
            return false;
        }

        Vehicle target = vehicles.get(targetVehicleId);

        return target.getColumn() + target.getLength() == size;
    }
    /**
     * Eltávolítja a céljárművet a tábláról.
     */
    public void removeTargetVehicle() {
        if (targetVehicleId != null) {
            vehicles.remove(targetVehicleId);
            targetVehicleId = null;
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

        Vehicle vehicle = vehicles.get(
                Character.toUpperCase(vehicleId));

        if (vehicle == null || distance == 0) {
            return false;
        }

        if (Math.abs((long) distance) > size) {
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

            movedVehicle = vehicle.moveTo(newRow, newColumn);

            if (!isInsideBoard(movedVehicle)
                    || overlapsAny(movedVehicle, vehicle.getId())) {
                return false;
            }
        }

        vehicles.put(vehicle.getId(), movedVehicle);
        return true;
    }

    /**
     * Ellenőrzi, hogy a jármű teljes egészében a táblán belül van-e.
     *
     * @param vehicle az ellenőrizendő jármű
     * @return igaz, ha a jármű minden mezője a táblán belül van
     */
    private boolean isInsideBoard(final Vehicle vehicle) {
        if (vehicle.getRow() >= size || vehicle.getColumn() >= size) {
            return false;
        }

        int endRow = vehicle.getRow()
                + (vehicle.isHorizontal() ? 0 : vehicle.getLength() - 1);

        int endColumn = vehicle.getColumn()
                + (vehicle.isHorizontal() ? vehicle.getLength() - 1 : 0);

        return endRow < size && endColumn < size;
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
