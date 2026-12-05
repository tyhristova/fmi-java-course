package bg.sofia.uni.fmi.mjt.asciiart.ramp;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DensityRampTest {
    @Test
    void charForThrowsWhenBrightnessIsNegative() {
        DensityRamp densityRamp = new DensityRamp();

        assertThrows(IllegalArgumentException.class,
            () -> densityRamp.charFor(-1),
            "Negative brightness should be rejected"
        );
    }

    @Test
    void charForThrowsWhenBrightnessIsAbove255() {
        DensityRamp densityRamp = new DensityRamp();

        assertThrows(IllegalArgumentException.class,
            () -> densityRamp.charFor(256),
            "Brightness above 255 should be rejected"
        );
    }

    @Test
    void charForReturnsAtSignForZeroBrightnessByDefault() {
        DensityRamp defaultRamp = new DensityRamp();

        char sign = defaultRamp.charFor(0);

        assertEquals('@', sign, "Zero brightness should map to '@' in default mode");
    }

    @Test
    void charForReturnsSpaceForMaxBrightnessByDefault() {
        DensityRamp defaultRamp = new DensityRamp();

        char sign = defaultRamp.charFor(255);

        assertEquals(' ', sign, "Maximum brightness should map to space in default mode");
    }

    @Test
    void charForReturnsAtSignForZeroBrightnessWhenNotInverted() {
        DensityRamp normalRamp = new DensityRamp(false);

        char sign = normalRamp.charFor(0);

        assertEquals('@', sign, "Zero brightness should map to '@' when not inverted");
    }

    @Test
    void charForReturnsSpaceForMaxBrightnessWhenNotInverted() {
        DensityRamp normalRamp = new DensityRamp(false);

        char sign = normalRamp.charFor(255);

        assertEquals(' ', sign, "Maximum brightness should map to space when not inverted");
    }

    @Test
    void charForReturnsSpaceForZeroBrightnessWhenInverted() {
        DensityRamp invertedRamp = new DensityRamp(true);

        char sign = invertedRamp.charFor(0);

        assertEquals(' ', sign, "Zero brightness should map to space when inverted");
    }

    @Test
    void charForReturnsAtSignForMaxBrightnessWhenInverted() {
        DensityRamp invertedRamp = new DensityRamp(true);

        char sign = invertedRamp.charFor(255);

        assertEquals('@', sign, "Maximum brightness should map to '@' when inverted");
    }
}
