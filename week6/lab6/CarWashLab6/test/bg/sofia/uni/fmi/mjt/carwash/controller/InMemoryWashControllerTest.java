
package bg.sofia.uni.fmi.mjt.carwash.controller;

import bg.sofia.uni.fmi.mjt.carwash.WashRequest;
import bg.sofia.uni.fmi.mjt.carwash.exception.WashUnavailableException;
import bg.sofia.uni.fmi.mjt.carwash.plan.WashPlan;
import bg.sofia.uni.fmi.mjt.carwash.plan.WashStep;
import bg.sofia.uni.fmi.mjt.carwash.vehicle.Vehicle;
import bg.sofia.uni.fmi.mjt.carwash.vehicle.VehicleType;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemoryWashControllerTest {

    @Test
    void testConstructorInitializesSuppliesAndEmptyHistory() {
        WashSupplies initialSupplies = new WashSupplies(100, 50, 20);

        InMemoryWashController controller =
            new InMemoryWashController(initialSupplies);

        assertEquals(initialSupplies, controller.getSupplies(),
            "Controller should store the initial supplies");
        assertTrue(controller.getAcceptedWashes().isEmpty(),
            "Wash history should initially be empty");
    }

    @Test
    void testConstructorThrowsWhenInitialSuppliesAreNull() {
        assertThrows(IllegalArgumentException.class,
            () -> new InMemoryWashController(null),
            "Constructor should reject null initial supplies");
    }

    @Test
    void testConstructorStartsOperational() {
        InMemoryWashController controller =
            new InMemoryWashController(new WashSupplies(0, 0, 0));

        WashRequest request = createRequest("A1000AA", WashStep.DRY);

        assertTrue(controller.submit(request),
            "Controller should be operational after initialization");
        assertEquals(List.of(request), controller.getAcceptedWashes(),
            "Accepted request should be recorded in the wash history");
    }

    @Test
    void testRefillIncreasesSuppliesWithoutChangingHistory() {
        InMemoryWashController controller =
            new InMemoryWashController(new WashSupplies(100, 50, 20));

        WashRequest request = createRequest("A1000AA", WashStep.DRY);
        assertTrue(controller.submit(request),
            "Initial dry request should be accepted");

        controller.refill(new WashSupplies(10, 5, 3));

        assertEquals(new WashSupplies(110, 55, 23),
            controller.getSupplies(),
            "Refill should add the additional supplies to the existing ones");
        assertEquals(List.of(request), controller.getAcceptedWashes(),
            "Refill should not modify the wash history");
    }

    @Test
    void testRefillThrowsWhenAdditionalSuppliesAreNull() {
        WashSupplies initialSupplies = new WashSupplies(100, 50, 20);

        InMemoryWashController controller =
            new InMemoryWashController(initialSupplies);

        assertThrows(IllegalArgumentException.class,
            () -> controller.refill(null),
            "Refill should reject null additional supplies");

        assertEquals(initialSupplies, controller.getSupplies(),
            "Invalid refill should not modify the existing supplies");
        assertTrue(controller.getAcceptedWashes().isEmpty(),
            "Invalid refill should not create wash history entries");
    }

    @Test
    void testRefillDoesNotChangeOperationalStatus() {
        InMemoryWashController controller =
            new InMemoryWashController(new WashSupplies(0, 0, 0));

        controller.setOperational(false);
        controller.refill(new WashSupplies(100, 50, 20));

        WashRequest request =
            createRequest("A1000AA", WashStep.SHAMPOO);

        assertThrows(WashUnavailableException.class,
            () -> controller.submit(request),
            "Refill should not reactivate a non-operational controller");

        assertEquals(new WashSupplies(100, 50, 20),
            controller.getSupplies(),
            "Submission to a non-operational controller should not consume supplies");
        assertTrue(controller.getAcceptedWashes().isEmpty(),
            "Unavailable washes should not be recorded in the history");
    }

    @Test
    void testSubmitThrowsWhenRequestIsNull() {
        InMemoryWashController controller =
            new InMemoryWashController(new WashSupplies(100, 50, 20));

        assertThrows(IllegalArgumentException.class,
            () -> controller.submit(null),
            "Submit should reject null wash requests");
    }

    @Test
    void testSubmitValidatesRequestBeforeOperationalStatus() {
        InMemoryWashController controller =
            new InMemoryWashController(new WashSupplies(100, 50, 20));

        controller.setOperational(false);

        assertThrows(IllegalArgumentException.class,
            () -> controller.submit(null),
            "Request validation should precede the operational status check");
    }

    @Test
    void testSubmitThrowsWhenControllerIsNotOperational() {
        WashSupplies initialSupplies = new WashSupplies(100, 50, 20);

        InMemoryWashController controller =
            new InMemoryWashController(initialSupplies);

        WashRequest request =
            createRequest("A1000AA", WashStep.SHAMPOO);

        controller.setOperational(false);

        assertThrows(WashUnavailableException.class,
            () -> controller.submit(request),
            "Non-operational controller should reject wash submissions");

        assertEquals(initialSupplies, controller.getSupplies(),
            "Unavailable washes should not consume supplies");
        assertTrue(controller.getAcceptedWashes().isEmpty(),
            "Unavailable washes should not be recorded in the history");
    }

    @Test
    void testSetOperationalAllowsSubmissionsAfterReactivation() {
        InMemoryWashController controller =
            new InMemoryWashController(new WashSupplies(0, 0, 0));

        controller.setOperational(false);
        controller.setOperational(true);

        WashRequest request = createRequest("A1000AA", WashStep.DRY);

        assertTrue(controller.submit(request),
            "Reactivated controller should accept valid wash requests");
        assertEquals(List.of(request), controller.getAcceptedWashes(),
            "Requests accepted after reactivation should be recorded");
    }

    @Test
    void testSubmitConsumesResourcesWhenRequestIsAccepted() {
        InMemoryWashController controller =
            new InMemoryWashController(new WashSupplies(30, 20, 10));

        WashRequest request = createRequest("A1000AA",
            WashStep.PREWASH,
            WashStep.SHAMPOO,
            WashStep.RINSE,
            WashStep.WAX,
            WashStep.DRY
        );

        assertTrue(controller.submit(request),
            "Request should be accepted when sufficient supplies are available");

        assertEquals(new WashSupplies(0, 0, 0),
            controller.getSupplies(),
            "Accepted wash should consume the resources required by all steps");
        assertEquals(List.of(request), controller.getAcceptedWashes(),
            "Successfully submitted request should be recorded in the history");
    }

    @Test
    void testSubmitRefusesWhenSuppliesAreInsufficient() {
        WashSupplies initialSupplies = new WashSupplies(4, 20, 0);

        InMemoryWashController controller =
            new InMemoryWashController(initialSupplies);

        WashRequest request =
            createRequest("A1000AA", WashStep.SHAMPOO);

        assertFalse(controller.submit(request),
            "Request should be refused when water supplies are insufficient");

        assertEquals(initialSupplies, controller.getSupplies(),
            "Refused request should not consume any supplies");
        assertTrue(controller.getAcceptedWashes().isEmpty(),
            "Refused request should not be recorded in the history");
    }

    @Test
    void testSubmitDoesNotPartiallyConsumeResourcesOnRefusal() {
        WashSupplies initialSupplies = new WashSupplies(15, 20, 0);

        InMemoryWashController controller =
            new InMemoryWashController(initialSupplies);

        WashRequest request = createRequest("A1000AA",
            WashStep.SHAMPOO,
            WashStep.RINSE
        );

        assertFalse(controller.submit(request),
            "Request should be refused when supplies cannot cover all steps");

        assertEquals(initialSupplies, controller.getSupplies(),
            "Refused submissions must not consume resources");
        assertTrue(controller.getAcceptedWashes().isEmpty(),
            "Refused multi-step requests should not be recorded in the history");
    }

    @Test
    void testSubmitCountsRepeatedStepConsumption() {
        InMemoryWashController controller =
            new InMemoryWashController(new WashSupplies(10, 40, 0));

        WashRequest request = createRequest("A1000AA",
            WashStep.SHAMPOO,
            WashStep.SHAMPOO
        );

        assertTrue(controller.submit(request),
            "Request should be accepted when supplies cover repeated steps");

        assertEquals(new WashSupplies(0, 0, 0),
            controller.getSupplies(),
            "Each occurrence of a step must consume resources");
        assertEquals(List.of(request), controller.getAcceptedWashes(),
            "Request containing repeated steps should be recorded once");
    }

    @Test
    void testSubmitRefusesWhenRepeatedStepsExceedSupplies() {
        WashSupplies initialSupplies = new WashSupplies(5, 20, 0);

        InMemoryWashController controller =
            new InMemoryWashController(initialSupplies);

        WashRequest request = createRequest("A1000AA",
            WashStep.SHAMPOO,
            WashStep.SHAMPOO
        );

        assertFalse(controller.submit(request),
            "Resources must cover every occurrence of a step");

        assertEquals(initialSupplies, controller.getSupplies(),
            "Refused repeated-step request should leave supplies unchanged");
        assertTrue(controller.getAcceptedWashes().isEmpty(),
            "Refused repeated-step request should not be recorded");
    }

    @Test
    void testGetSuppliesReturnsSnapshot() {
        InMemoryWashController controller =
            new InMemoryWashController(new WashSupplies(10, 20, 30));

        WashSupplies snapshot = controller.getSupplies();

        controller.refill(new WashSupplies(5, 5, 5));

        assertEquals(new WashSupplies(10, 20, 30), snapshot,
            "Previously returned supplies snapshot should remain unchanged");
        assertEquals(new WashSupplies(15, 25, 35),
            controller.getSupplies(),
            "Current supplies should reflect the refill");
    }

    @Test
    void testGetAcceptedWashesReturnsUnmodifiableSnapshot() {
        InMemoryWashController controller =
            new InMemoryWashController(new WashSupplies(0, 0, 0));

        WashRequest first = createRequest("A1000AA", WashStep.DRY);
        WashRequest second = createRequest("A2000BB", WashStep.DRY);

        assertTrue(controller.submit(first),
            "First wash request should be accepted");

        List<WashRequest> snapshot = controller.getAcceptedWashes();

        assertThrows(UnsupportedOperationException.class,
            () -> snapshot.add(second),
            "Returned wash history should be unmodifiable");

        assertTrue(controller.submit(second),
            "Second wash request should be accepted");

        assertEquals(List.of(first), snapshot,
            "Previously returned history must remain unchanged");

        assertEquals(List.of(first, second),
            controller.getAcceptedWashes(),
            "Current wash history should contain both accepted requests");
    }

    @Test
    void testSubmitPreservesSubmissionOrder() {
        InMemoryWashController controller =
            new InMemoryWashController(new WashSupplies(0, 0, 0));

        WashRequest first = createRequest("A1000AA", WashStep.DRY);
        WashRequest second = createRequest("A2000BB", WashStep.DRY);

        assertTrue(controller.submit(first),
            "First wash request should be accepted");
        assertTrue(controller.submit(second),
            "Second wash request should be accepted");

        assertEquals(List.of(first, second),
            controller.getAcceptedWashes(),
            "Accepted requests must retain submission order");
    }

    @Test
    void testSubmitRecordsRepeatedRequestsSeparately() {
        InMemoryWashController controller =
            new InMemoryWashController(new WashSupplies(0, 0, 0));

        WashRequest request = createRequest("A1000AA", WashStep.DRY);

        assertTrue(controller.submit(request),
            "First submission of the request should be accepted");
        assertTrue(controller.submit(request),
            "Repeated submission of the same request should be accepted");

        assertEquals(List.of(request, request),
            controller.getAcceptedWashes(),
            "Each accepted submission must have a separate history entry");
    }

    private static WashRequest createRequest(
        String registrationNumber, WashStep... steps) {

        Vehicle vehicle = new Vehicle(
            registrationNumber, VehicleType.CAR
        );

        WashPlan plan = new WashPlan(
            "Test", 600, List.of(steps)
        );

        return new WashRequest(vehicle, plan);
    }
}
