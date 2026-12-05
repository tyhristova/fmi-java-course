
package bg.sofia.uni.fmi.mjt.carwash.washpackage;

import bg.sofia.uni.fmi.mjt.carwash.exception.UnsupportedVehicleException;
import bg.sofia.uni.fmi.mjt.carwash.plan.WashPlan;
import bg.sofia.uni.fmi.mjt.carwash.plan.WashStep;
import bg.sofia.uni.fmi.mjt.carwash.vehicle.Vehicle;
import bg.sofia.uni.fmi.mjt.carwash.vehicle.VehicleType;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class VanWashPackageTest {

    @Test
    void testCreatePlanReturnsCorrectPlanForVan() {
        VanWashPackage washPackage = new VanWashPackage();
        Vehicle vehicle = new Vehicle("A9090PC", VehicleType.VAN);

        WashPlan plan = washPackage.createPlan(vehicle);

        assertAll(
            () -> assertEquals("Van", plan.packageName(),
                "Package name should be Van"),
            () -> assertEquals(1500, plan.priceCents(),
                "Van wash package should have the correct price"),
            () -> assertEquals(
                List.of(
                    WashStep.PREWASH,
                    WashStep.SHAMPOO,
                    WashStep.RINSE,
                    WashStep.DRY
                ),
                plan.steps(),
                "Van wash plan should contain all required steps in the correct order"
            )
        );
    }

    @Test
    void testCreatePlanThrowsWhenVehicleIsNull() {
        VanWashPackage washPackage = new VanWashPackage();

        assertThrows(IllegalArgumentException.class,
            () -> washPackage.createPlan(null),
            "Create plan should reject null vehicles");
    }

    @Test
    void testCreatePlanThrowsWhenVehicleIsUnsupported() {
        VanWashPackage washPackage = new VanWashPackage();
        Vehicle vehicle = new Vehicle("A9090PC", VehicleType.CAR);

        assertThrows(UnsupportedVehicleException.class,
            () -> washPackage.createPlan(vehicle),
            "Van wash package should reject unsupported vehicle types");
    }

    @Test
    void testCreatePlanReturnsUniquePlanForEachCall() {
        VanWashPackage washPackage = new VanWashPackage();
        Vehicle vehicle = new Vehicle("A9090PC", VehicleType.VAN);

        WashPlan firstPlan = washPackage.createPlan(vehicle);
        WashPlan secondPlan = washPackage.createPlan(vehicle);

        assertNotSame(firstPlan, secondPlan,
            "Each call should create a new wash plan instance");
        assertEquals(firstPlan, secondPlan,
            "Wash plans created for the same vehicle should be equal");
    }

    @Test
    void testCreatePlanReturnsImmutablePlan() {
        VanWashPackage washPackage = new VanWashPackage();
        Vehicle vehicle = new Vehicle("A9090PC", VehicleType.VAN);

        WashPlan plan = washPackage.createPlan(vehicle);

        assertThrows(UnsupportedOperationException.class,
            () -> plan.steps().add(WashStep.WAX),
            "Steps of the created wash plan must be immutable");
    }

    @Test
    void testCreatePlanDoesNotAccumulateStepsAcrossCalls() {
        VanWashPackage washPackage = new VanWashPackage();
        Vehicle vehicle = new Vehicle("A9090PC", VehicleType.VAN);

        WashPlan firstPlan = washPackage.createPlan(vehicle);
        WashPlan secondPlan = washPackage.createPlan(vehicle);

        List<WashStep> expectedSteps = List.of(
            WashStep.PREWASH,
            WashStep.SHAMPOO,
            WashStep.RINSE,
            WashStep.DRY
        );

        assertAll(
            () -> assertEquals(expectedSteps, firstPlan.steps(),
                "First plan must retain its original steps"),
            () -> assertEquals(expectedSteps, secondPlan.steps(),
                "Repeated calls must not accumulate steps")
        );
    }
}