package bg.sofia.uni.fmi.mjt.carwash.plan;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class WashPlanTest {
    @Test
    void testConstructorCreatesValidWashPlan() {
        List<WashStep> steps = List.of(WashStep.SHAMPOO, WashStep.RINSE);

        WashPlan plan = new WashPlan("Basic", 600, steps);

        assertAll(
            () -> assertEquals("Basic", plan.packageName(),
                "Package name should match the supplied value"),
            () -> assertEquals(600, plan.priceCents(),
                "Price should match the supplied value"),
            () -> assertEquals(steps, plan.steps(),
                "Wash steps should match the supplied steps")
        );
    }

    @Test
    void testConstructorThrowsWhenPackageNameIsNull() {
        assertThrows(IllegalArgumentException.class,
            () -> new WashPlan(null, 600, List.of(WashStep.SHAMPOO, WashStep.RINSE)),
            "Constructor should reject null package names"
        );
    }

    @Test
    void testConstructorThrowsWhenPackageNameIsBlank() {
        assertThrows(IllegalArgumentException.class,
            () -> new WashPlan("     ", 600, List.of(WashStep.SHAMPOO, WashStep.RINSE)),
            "Constructor should reject blank package names"
        );
    }

    @Test
    void testConstructorThrowsWhenPriceIsZero() {
        assertThrows(IllegalArgumentException.class,
            () -> new WashPlan("Basic", 0, List.of(WashStep.SHAMPOO, WashStep.RINSE)),
            "Constructor should reject a price of zero"
        );
    }

    @Test
    void testConstructorThrowsWhenPriceIsNegative() {
        assertThrows(IllegalArgumentException.class,
            () -> new WashPlan("Basic", -1, List.of(WashStep.SHAMPOO, WashStep.RINSE)),
            "Constructor should reject negative prices"
        );
    }

    @Test
    void testConstructorThrowsWhenStepsAreNull() {
        assertThrows(IllegalArgumentException.class,
            () -> new WashPlan("Basic", 600, null),
            "Constructor should reject a null list of wash steps"
        );
    }

    @Test
    void testConstructorThrowsWhenStepsAreEmpty() {
        assertThrows(IllegalArgumentException.class,
            () -> new WashPlan("Basic", 600, List.of()),
            "Constructor should reject an empty list of wash steps"
        );
    }

    @Test
    void testConstructorThrowsWhenStepsContainNull() {
        List<WashStep> steps = Arrays.asList(
            WashStep.SHAMPOO, null, WashStep.RINSE
        );

        assertThrows(IllegalArgumentException.class,
            () -> new WashPlan("Basic", 600, steps),
            "Constructor should reject a list containing null wash steps"
        );
    }

    @Test
    void testStepsAreUnmodifiable() {
        List<WashStep> steps = new ArrayList<>(
            List.of(WashStep.SHAMPOO, WashStep.RINSE)
        );

        WashPlan plan = new WashPlan("Basic", 600, steps);

        assertThrows(UnsupportedOperationException.class,
            () -> plan.steps().add(WashStep.WAX),
            "Steps must be immutable"
        );
    }

    @Test
    void testConstructorDefensivelyCopiesSteps() {
        List<WashStep> steps = new ArrayList<>(
            List.of(WashStep.SHAMPOO, WashStep.RINSE)
        );

        WashPlan plan = new WashPlan("Basic", 600, steps);

        steps.add(WashStep.WAX);

        assertEquals(
            List.of(WashStep.SHAMPOO, WashStep.RINSE),
            plan.steps(),
            "Changes to the input list must not affect the plan"
        );
    }

    @Test
    void testStepsPreserveOrderAndDuplicates() {
        List<WashStep> steps = List.of(WashStep.SHAMPOO, WashStep.RINSE, WashStep.SHAMPOO);

        WashPlan plan = new WashPlan("Basic", 600, steps);

        assertEquals(steps, plan.steps(),
            "Wash steps must preserve their order and duplicates"
        );
    }
}
