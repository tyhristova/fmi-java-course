package bg.sofia.uni.fmi.mjt.carwash.controller;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class WashSuppliesTest {
    @Test
    void testConstructorStoresSuppliesCorrectly() {
        WashSupplies supplies = new WashSupplies(10, 20, 30);

        assertAll(
            () -> assertEquals(10, supplies.waterLitres(),
                "Water amount should match the supplied value"),
            () -> assertEquals(20, supplies.shampooMl(),
                "Shampoo amount should match the supplied value"),
            () -> assertEquals(30, supplies.waxMl(),
                "Wax amount should match the supplied value")
        );
    }

    @Test
    void testConstructorAcceptsZeroSupplies() {
        WashSupplies supplies = new WashSupplies(0, 0, 0);

        assertAll(
            () -> assertEquals(0, supplies.waterLitres(),
                "Water amount should be allowed to be zero"),
            () -> assertEquals(0, supplies.shampooMl(),
                "Shampoo amount should be allowed to be zero"),
            () -> assertEquals(0, supplies.waxMl(),
                "Wax amount should be allowed to be zero")
        );
    }

    @Test
    void testConstructorThrowsWhenWaterIsNegative() {
        assertThrows(IllegalArgumentException.class,
            () -> new WashSupplies(-1, 1, 1),
            "Constructor should reject negative water amounts");
    }

    @Test
    void testConstructorThrowsWhenShampooIsNegative() {
        assertThrows(IllegalArgumentException.class,
            () -> new WashSupplies(1, -1, 1),
            "Constructor should reject negative shampoo amounts");
    }

    @Test
    void testConstructorThrowsWhenWaxIsNegative() {
        assertThrows(IllegalArgumentException.class,
            () -> new WashSupplies(1, 1, -1),
            "Constructor should reject negative wax amounts");
    }
}
