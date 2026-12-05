package bg.sofia.uni.fmi.mjt.carwash;

import bg.sofia.uni.fmi.mjt.carwash.plan.WashPlan;
import bg.sofia.uni.fmi.mjt.carwash.plan.WashStep;
import bg.sofia.uni.fmi.mjt.carwash.vehicle.Vehicle;
import bg.sofia.uni.fmi.mjt.carwash.vehicle.VehicleType;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class WashRequestTest {
    @Test
    void testConstructorRetainsVehicleAndPlan() {
        Vehicle vehicle = new Vehicle("A9090PC", VehicleType.CAR);
        WashPlan plan = new WashPlan("Basic", 600, List.of(WashStep.SHAMPOO, WashStep.RINSE));

        WashRequest request = new WashRequest(vehicle, plan);

        assertSame(vehicle, request.vehicle(),
            "Wash request should retain the original vehicle instance");
        assertSame(plan, request.plan(),
            "Wash request should retain the original wash plan instance");
    }

    @Test
    void testConstructorThrowsWhenVehicleIsNull() {
        List<WashStep> steps = List.of(WashStep.SHAMPOO, WashStep.RINSE);
        WashPlan plan = new WashPlan("Basic", 600, steps);

        assertThrows(IllegalArgumentException.class,
            () -> new WashRequest(null, plan),
            "Constructor should reject null vehicles"
        );
    }

    @Test
    void testConstructorThrowsWhenPlanIsNull() {
        Vehicle vehicle = new Vehicle("A9090PC", VehicleType.CAR);

        assertThrows(IllegalArgumentException.class,
            () -> new WashRequest(vehicle, null),
            "Constructor should reject null wash plans"
        );
    }
}
