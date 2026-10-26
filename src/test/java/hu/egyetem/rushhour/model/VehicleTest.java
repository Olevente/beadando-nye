
package hu.egyetem.rushhour.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class VehicleTest {

    @Test
    void shouldCreateVehicle() {
        Vehicle vehicle = new Vehicle('a', 2, true, 1, 2);

        assertEquals('A', vehicle.getId());
        assertEquals(2, vehicle.getLength());
        assertTrue(vehicle.isHorizontal());
        assertEquals(1, vehicle.getRow());
        assertEquals(2, vehicle.getColumn());
    }

    @Test
    void shouldRejectInvalidId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Vehicle('1', 2, true, 0, 0));
    }

    @Test
    void shouldRejectTooShortVehicle() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Vehicle('A', 1, true, 0, 0));
    }

    @Test
    void shouldRejectNegativePosition() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Vehicle('A', 2, true, -1, 0));
    }

    @Test
    void shouldMoveToNewPositionWithoutChangingOriginal() {
        Vehicle original = new Vehicle('A', 2, true, 1, 0);

        Vehicle moved = original.moveTo(1, 2);

        assertEquals(0, original.getColumn());
        assertEquals(2, moved.getColumn());
        assertEquals(original.getId(), moved.getId());
    }
}
