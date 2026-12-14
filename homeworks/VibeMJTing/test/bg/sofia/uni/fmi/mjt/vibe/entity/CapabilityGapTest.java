package bg.sofia.uni.fmi.mjt.vibe.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class CapabilityGapTest {
    @Test
    void testConstructorInitializesCapabilityGapCorrectly() {
        CapabilityGap gap = new CapabilityGap(Capability.CODING, 5);

        assertEquals(Capability.CODING, gap.capability(), "Capability should match the value passed to constructor");
        assertEquals(5, gap.unlockedPromptCount(),
            "Unlocked prompt count should match the value passed to constructor"
        );
    }

    @Test
    void testConstructorThrowsWhenCapabilityIsNull() {
        assertThrows(IllegalArgumentException.class,
            () -> new CapabilityGap(null, 5),
            "Constructor must reject null capability"
        );
    }

    @Test
    void testConstructorThrowsWhenUnlockedPromptCountIsNegative() {
        assertThrows(IllegalArgumentException.class,
            () -> new CapabilityGap(Capability.CODING, -1),
            "Constructor must reject negative unlocked prompt count"
        );
    }

    @Test
    void testConstructorAcceptsZeroUnlockedPromptCount() {
        CapabilityGap gap = new CapabilityGap(Capability.CODING, 0);

        assertEquals(0, gap.unlockedPromptCount(),
            "Constructor should accept zero unlocked prompt count");
    }
}
