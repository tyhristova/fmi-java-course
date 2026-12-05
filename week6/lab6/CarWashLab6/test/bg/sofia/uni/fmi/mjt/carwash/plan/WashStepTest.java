package bg.sofia.uni.fmi.mjt.carwash.plan;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

class WashStepTest {
    @Test
    void testPrewashResourceConsumption() {
        WashStep step = WashStep.PREWASH;

        assertAll(
            () -> assertEquals(10, step.getWaterLitres(),
                "Prewash should consume 10 litres of water"),
            () -> assertEquals(0, step.getShampooMl(),
                "Prewash should not consume shampoo"),
            () -> assertEquals(0, step.getWaxMl(),
                "Prewash should not consume wax")
        );
    }

    @Test
    void testShampooResourceConsumption() {
        WashStep step = WashStep.SHAMPOO;

        assertAll(
            () -> assertEquals(5, step.getWaterLitres(),
                "Shampoo step should consume 5 litres of water"),
            () -> assertEquals(20, step.getShampooMl(),
                "Shampoo step should consume 20 ml of shampoo"),
            () -> assertEquals(0, step.getWaxMl(),
                "Shampoo step should not consume wax")
        );
    }

    @Test
    void testRinseResourceConsumption() {
        WashStep step = WashStep.RINSE;

        assertAll(
            () -> assertEquals(15, step.getWaterLitres(),
                "Rinse should consume 15 litres of water"),
            () -> assertEquals(0, step.getShampooMl(),
                "Rinse should not consume shampoo"),
            () -> assertEquals(0, step.getWaxMl(),
                "Rinse should not consume wax")
        );
    }

    @Test
    void testWaxResourceConsumption() {
        WashStep step = WashStep.WAX;

        assertAll(
            () -> assertEquals(0, step.getWaterLitres(),
                "Wax step should not consume water"),
            () -> assertEquals(0, step.getShampooMl(),
                "Wax step should not consume shampoo"),
            () -> assertEquals(10, step.getWaxMl(),
                "Wax step should consume 10 ml of wax")
        );
    }

    @Test
    void testDryResourceConsumption() {
        WashStep step = WashStep.DRY;

        assertAll(
            () -> assertEquals(0, step.getWaterLitres(),
                "Dry step should not consume water"),
            () -> assertEquals(0, step.getShampooMl(),
                "Dry step should not consume shampoo"),
            () -> assertEquals(0, step.getWaxMl(),
                "Dry step should not consume wax")
        );
    }
}
