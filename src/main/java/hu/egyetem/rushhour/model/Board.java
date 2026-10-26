
package hu.egyetem.rushhour.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * A Rush Hour játék játéktáblája.
 */
public class Board {

    private final int size;
    private final Map<Character, Vehicle> vehicles;

    public Board(int size) {
        if (size <= 0) {
            throw new IllegalArgumentException(
                    "A tábla mérete pozitív kell legyen.");
        }

        this.size = size;
        this.vehicles = new LinkedHashMap<>();
    }

    public int getSize() {
        return size;
    }

    public List<Vehicle> getVehicles() {
        return Collections.unmodifiableList(
                new ArrayList<>(vehicles.values()));
    }

    public Optional<Vehicle> getVehicle(char id) {
        return Optional.ofNullable(
                vehicles.get(Character.toUpperCase(id)));
    }

    /**
     * Elhelyez egy járművet, ha az nem ütközik másikkal
     * és teljes egészében a táblán belül marad.
     */
    public void addVehicle(Vehicle vehicle) {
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
     * Megpróbálja elmozdítani a járművet a saját
     * tengelye mentén, a megadott számú mezővel.
     * A táblán kívülre csúszás itt még nem megengedett.
     */
    public boolean moveVehicle(char id, int distance) {
        Vehicle vehicle = vehicles.get(Character.toUpperCase(id));

        if (vehicle == null || distance == 0) {
            return false;
        }

        int newRow = vehicle.getRow();
        int newColumn = vehicle.getColumn();

        if (vehicle.isHorizontal()) {
            newColumn += distance;
        } else {
            newRow += distance;
        }

        Vehicle movedVehicle = vehicle.moveTo(newRow, newColumn);

        if (!isInsideBoard(movedVehicle)
                || overlapsAny(movedVehicle, vehicle.getId())) {
            return false;
        }

        vehicles.put(vehicle.getId(), movedVehicle);
        return true;
    }

    private boolean isInsideBoard(Vehicle vehicle) {
        if (vehicle.getRow() >= size || vehicle.getColumn() >= size) {
            return false;
        }

        int endRow = vehicle.getRow()
                + (vehicle.isHorizontal() ? 0 : vehicle.getLength() - 1);
        int endColumn = vehicle.getColumn()
                + (vehicle.isHorizontal() ? vehicle.getLength() - 1 : 0);

        return endRow < size && endColumn < size;
    }

    private boolean overlapsAny(Vehicle candidate, Character ignoredId) {
        for (Vehicle other : vehicles.values()) {
            if (ignoredId != null && other.getId() == ignoredId) {
                continue;
            }

            if (overlaps(candidate, other)) {
                return true;
            }
        }

        return false;
    }

    private boolean overlaps(Vehicle first, Vehicle second) {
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
