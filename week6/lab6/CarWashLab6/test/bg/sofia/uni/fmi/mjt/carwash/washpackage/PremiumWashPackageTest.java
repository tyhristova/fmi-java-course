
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

class PremiumWashPackageTest {

    @Test
    void testCreatePlanReturnsCorrectPlanForCar() {
        PremiumWashPackage washPackage = new PremiumWashPackage();
        Vehicle vehicle = new Vehicle("A9090PC", VehicleType.CAR);

        WashPlan plan = washPackage.createPlan(vehicle);

        assertAll(
            () -> assertEquals("Premium", plan.packageName(),
                "Package name should be Premium"),
            () -> assertEquals(1000, plan.priceCents(),
                "Premium wash package should have the correct price"),
            () -> assertEquals(
                List.of(
                    WashStep.PREWASH,
                    WashStep.SHAMPOO,
                    WashStep.RINSE,
                    WashStep.WAX,
                    WashStep.DRY
                ),
                plan.steps(),
                "Premium wash plan should contain all required steps in the correct order"
            )
        );
    }

    @Test
    void testCreatePlanThrowsWhenVehicleIsNull() {
        PremiumWashPackage washPackage = new PremiumWashPackage();

        assertThrows(IllegalArgumentException.class,
            () -> washPackage.createPlan(null),
            "Create plan should reject null vehicles");
    }

    @Test
    void testCreatePlanThrowsWhenVehicleIsUnsupported() {
        PremiumWashPackage washPackage = new PremiumWashPackage();
        Vehicle vehicle = new Vehicle("A9090PC", VehicleType.VAN);

        assertThrows(UnsupportedVehicleException.class,
            () -> washPackage.createPlan(vehicle),
            "Premium wash package should reject unsupported vehicle types");
    }

    @Test
    void testCreatePlanReturnsUniquePlanForEachCall() {
        PremiumWashPackage washPackage = new PremiumWashPackage();
        Vehicle vehicle = new Vehicle("A9090PC", VehicleType.CAR);

        WashPlan firstPlan = washPackage.createPlan(vehicle);
        WashPlan secondPlan = washPackage.createPlan(vehicle);

        assertNotSame(firstPlan, secondPlan,
            "Each call should create a new wash plan instance");
        assertEquals(firstPlan, secondPlan,
            "Wash plans created for the same vehicle should be equal");
    }

    @Test
    void testCreatePlanReturnsImmutablePlan() {
        PremiumWashPackage washPackage = new PremiumWashPackage();
        Vehicle vehicle = new Vehicle("A9090PC", VehicleType.CAR);

        WashPlan plan = washPackage.createPlan(vehicle);

        assertThrows(UnsupportedOperationException.class,
            () -> plan.steps().add(WashStep.RINSE),
            "Steps of the created wash plan must be immutable");
    }
}