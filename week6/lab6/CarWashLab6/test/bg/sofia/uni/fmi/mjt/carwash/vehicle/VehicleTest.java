package bg.sofia.uni.fmi.mjt.carwash.vehicle;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class VehicleTest {
    @Test
    void testConstructorCreatesValidVehicle() {
        Vehicle vehicle = new Vehicle("A9090PC", VehicleType.CAR);

        assertEquals("A9090PC", vehicle.registrationNumber(),
            "Registration number should match the supplied value");
        assertEquals(VehicleType.CAR, vehicle.type(),
            "Vehicle type should match the supplied type");
    }

    @Test
    void testConstructorThrowsWhenRegistrationNumberIsNull() {
        assertThrows(IllegalArgumentException.class,
            () -> new Vehicle(null, VehicleType.CAR),
            "Registration number must not be null"
        );
    }

    @Test
    void testConstructorThrowsWhenRegistrationNumberIsBlank() {
        assertThrows(IllegalArgumentException.class,
            () -> new Vehicle("", VehicleType.CAR),
            "Empty registration numbers must be rejected"
        );

        assertThrows(IllegalArgumentException.class,
            () -> new Vehicle("   ", VehicleType.CAR),
            "Whitespace-only registration numbers must be rejected"
        );
    }

    @Test
    void testConstructorThrowsWhenTypeIsNull() {
        assertThrows(IllegalArgumentException.class,
            () -> new Vehicle("A9090PC", null),
            "Vehicle type must not be null"
        );
    }

    @Test
    void testConstructorPreservesRegistrationNumber() {
        Vehicle vehicle = new Vehicle(" A9090PC     ", VehicleType.CAR);

        assertEquals(" A9090PC     ", vehicle.registrationNumber(),
            "Registration number must not be trimmed"
        );
    }
}
