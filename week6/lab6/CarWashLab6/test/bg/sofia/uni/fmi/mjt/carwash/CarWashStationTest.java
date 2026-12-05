package bg.sofia.uni.fmi.mjt.carwash;

import bg.sofia.uni.fmi.mjt.carwash.controller.WashController;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

import bg.sofia.uni.fmi.mjt.carwash.vehicle.Vehicle;
import bg.sofia.uni.fmi.mjt.carwash.vehicle.VehicleType;
import bg.sofia.uni.fmi.mjt.carwash.washpackage.WashPackage;
import bg.sofia.uni.fmi.mjt.carwash.washpackage.BasicWashPackage;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;

class CarWashStationTest {

    @Test
    void testConstructorInitializesStationCorrectly() {
        WashController controller = mock();

        CarWashStation station = new CarWashStation(2000, controller);

        assertEquals(2000, station.getCreditCents(),
            "Station credit should match the initial credit");
        assertTrue(station.getAcceptedWashes().isEmpty(),
            "Wash history should initially be empty");

        verifyNoInteractions(controller);
    }

    @Test
    void testConstructorThrowsWhenNegativeCredit() {
        WashController controller = mock();

        assertThrows(IllegalArgumentException.class,
            () -> new CarWashStation(-1, controller),
            "Constructor should reject negative initial credit"
        );
    }

    @Test
    void testConstructorThrowsWhenNullController() {
        assertThrows(IllegalArgumentException.class,
            () -> new CarWashStation(100, null),
            "Constructor should reject a null wash controller"
        );
    }

    @Test
    void testAddCreditIncreasesBalance() {
        WashController controller = mock();
        CarWashStation station = new CarWashStation(100, controller);

        station.addCredit(50);

        assertEquals(150, station.getCreditCents(),
            "Adding credit should increase the existing balance");
        assertTrue(station.getAcceptedWashes().isEmpty(),
            "Adding credit should not modify the wash history");

        verifyNoInteractions(controller);
    }

    @Test
    void testAddCreditThrowsWhenAmountIsZero() {
        WashController controller = mock();
        CarWashStation station = new CarWashStation(100, controller);

        assertThrows(IllegalArgumentException.class,
            () -> station.addCredit(0),
            "Add credit should reject an amount of zero"
        );

        assertEquals(100, station.getCreditCents(),
            "Balance should remain unchanged after adding zero credit");
        assertTrue(station.getAcceptedWashes().isEmpty(),
            "Invalid credit addition should not modify the wash history");

        verifyNoInteractions(controller);
    }

    @Test
    void testAddCreditThrowsWhenAmountIsNegative() {
        WashController controller = mock();
        CarWashStation station = new CarWashStation(100, controller);

        assertThrows(IllegalArgumentException.class,
            () -> station.addCredit(-50),
            "Add credit should reject negative amounts"
        );

        assertEquals(100, station.getCreditCents(),
            "Balance should remain unchanged after adding negative credit");
        assertTrue(station.getAcceptedWashes().isEmpty(),
            "Invalid credit addition should not modify the wash history");

        verifyNoInteractions(controller);
    }

    @Test
    void testGetAcceptedWashesReturnsUnmodifiableList() {
        WashController controller = mock();
        CarWashStation station = new CarWashStation(2000, controller);

        List<WashRequest> history = station.getAcceptedWashes();

        assertThrows(UnsupportedOperationException.class,
            () -> history.add(null),
            "Returned wash history should be unmodifiable"
        );
    }

    @Test
    void testGetAcceptedWashesReturnsSnapshot() {
        WashController controller = mock();
        WashPackage washPackage = new BasicWashPackage();
        Vehicle vehicle = new Vehicle("CA1234AB", VehicleType.CAR);

        when(controller.submit(any(WashRequest.class))).thenReturn(true);

        CarWashStation station = new CarWashStation(2000, controller);

        List<WashRequest> snapshot = station.getAcceptedWashes();

        assertTrue(station.requestWash(vehicle, washPackage),
            "Valid wash request with sufficient credit should be accepted");

        assertTrue(snapshot.isEmpty(),
            "Previously returned snapshot must remain unchanged");
        assertEquals(1, station.getAcceptedWashes().size(),
            "Current history must include the newly accepted request"
        );
    }

    @Test
    void testGetAcceptedWashesPreservesSubmissionOrder() {
        WashController controller = mock();
        WashPackage washPackage = new BasicWashPackage();

        Vehicle first = new Vehicle("CA1234AB", VehicleType.CAR);
        Vehicle second = new Vehicle("CB5678CD", VehicleType.CAR);

        when(controller.submit(any(WashRequest.class))).thenReturn(true);

        CarWashStation station = new CarWashStation(2000, controller);

        assertTrue(station.requestWash(first, washPackage),
            "First wash request should be accepted");
        assertTrue(station.requestWash(second, washPackage),
            "Second wash request should be accepted");

        List<WashRequest> history = station.getAcceptedWashes();

        assertEquals(2, history.size(),
            "Wash history should contain both accepted requests");
        assertEquals(first, history.get(0).vehicle(),
            "First accepted request must appear first in history"
        );
        assertEquals(second, history.get(1).vehicle(),
            "Second accepted request must appear second in history"
        );
    }

    @Test
    void testGetAcceptedWashesKeepsRepeatedRequests() {
        WashController controller = mock();
        WashPackage washPackage = new BasicWashPackage();
        Vehicle vehicle = new Vehicle("CA1234AB", VehicleType.CAR);

        when(controller.submit(any(WashRequest.class))).thenReturn(true);

        CarWashStation station = new CarWashStation(2000, controller);

        assertTrue(station.requestWash(vehicle, washPackage),
            "First wash request should be accepted");
        assertTrue(station.requestWash(vehicle, washPackage),
            "Repeated wash request should also be accepted");

        List<WashRequest> history = station.getAcceptedWashes();

        assertEquals(2, history.size(),
            "Each accepted request must be recorded, even if it is repeated"
        );
        assertEquals(history.get(0), history.get(1),
            "Repeated requests for the same vehicle and package should be equal");
    }
}