package bg.sofia.uni.fmi.mjt.vibe.routing;

import bg.sofia.uni.fmi.mjt.vibe.entity.Capability;
import bg.sofia.uni.fmi.mjt.vibe.entity.Model;
import bg.sofia.uni.fmi.mjt.vibe.entity.Prompt;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class EligibilityCheckerTest {
    private EligibilityChecker checker;
    private Prompt prompt;
    private Model model;

    @BeforeEach
    void setUp() {
        checker = new EligibilityChecker();

        prompt = new Prompt(
            "prompt1", Set.of(Capability.CODING, Capability.MULTILINGUAL), 1000, new BigDecimal("2.0"), 500
        );

        model = createModel(
            Set.of(Capability.CODING, Capability.MULTILINGUAL), "1.0", 200, 2000
        );
    }

    private Model createModel(Set<Capability> capabilities, String cost, int latency, int contextWindow) {
        return new Model(
            "model1", capabilities, new BigDecimal(cost), latency, contextWindow, 0.8, 10
        );
    }

    @Test
    void testIsEligibleReturnsTrueWhenAllConstraintsAreSatisfied() {
        assertTrue(checker.isEligible(model, prompt), "Model satisfying all constraints must be eligible");
    }

    @Test
    void testIsEligibleReturnsFalseWhenRequiredCapabilityIsMissing() {
        Model missingCapabilityModel = createModel(Set.of(Capability.CODING), "1.0", 200, 2000);

        assertFalse(checker.isEligible(missingCapabilityModel, prompt),
            "Model missing a required capability must not be eligible"
        );
    }

    @Test
    void testIsEligibleReturnsFalseWhenContextWindowIsInsufficient() {
        Model smallContextModel = createModel(model.capabilities(), "1.0", 200, 500);

        assertFalse(checker.isEligible(smallContextModel, prompt),
            "Model with insufficient context window must not be eligible"
        );
    }

    @Test
    void testIsEligibleReturnsFalseWhenCostExceedsMaximum() {
        Model expensiveModel = createModel(model.capabilities(), "3.0", 200, 2000);

        assertFalse(checker.isEligible(expensiveModel, prompt),
            "Model exceeding maximum cost must not be eligible"
        );
    }

    @Test
    void testIsEligibleReturnsFalseWhenLatencyExceedsMaximum() {
        Model slowModel = createModel(model.capabilities(), "1.0", 1000, 2000);

        assertFalse(checker.isEligible(slowModel, prompt),
            "Model exceeding maximum latency must not be eligible"
        );
    }

    @Test
    void testIsEligibleReturnsTrueWhenConstraintsMatchExactly() {
        Model exactMatchModel = createModel(model.capabilities(), "2.00", 500, 1000);

        assertTrue(checker.isEligible(exactMatchModel, prompt),
            "Model matching all constraint boundaries must be eligible"
        );
    }

    @Test
    void testIsEligibleReturnsTrueWhenModelHasAdditionalCapabilities() {
        Model additionalCapabilitiesModel = createModel(
            Set.of(Capability.CODING, Capability.MULTILINGUAL, Capability.AUDIO), "1.0", 200, 2000
        );

        assertTrue(checker.isEligible(additionalCapabilitiesModel, prompt),
            "Model with additional capabilities must be eligible"
        );
    }

    @Test
    void testIsEligibleThrowsWhenModelIsNull() {
        assertThrows(IllegalArgumentException.class,
            () -> checker.isEligible(null, prompt),
            "IsEligible must not accept null model"
        );
    }

    @Test
    void testIsEligibleThrowsWhenPromptIsNull() {
        assertThrows(IllegalArgumentException.class,
            () -> checker.isEligible(model, null),
            "IsEligible must not accept null prompt"
        );
    }

    @Test
    void testSatisfiesResourceConstraintsReturnsTrue() {
        assertTrue(checker.satisfiesResourceConstraints(model, prompt),
            "Model satisfying all resource constraints must pass"
        );
    }

    @Test
    void testSatisfiesResourceConstraintsIgnoresCapabilities() {
        Model differentCapabilitiesModel = createModel(Set.of(Capability.AUDIO), "1.0", 200, 2000);

        assertTrue(checker.satisfiesResourceConstraints(differentCapabilitiesModel, prompt),
            "Resource constraints check must not depend on capabilities"
        );
    }

    @Test
    void testSatisfiesResourceConstraintsReturnsFalseWhenContextWindowIsInsufficient() {
        Model smallContextModel = createModel(model.capabilities(), "1.0", 200, 500);

        assertFalse(checker.satisfiesResourceConstraints(smallContextModel, prompt),
            "Model with insufficient context window must not satisfy resource constraints"
        );
    }

    @Test
    void testSatisfiesResourceConstraintsReturnsFalseWhenCostExceedsMaximum() {
        Model expensiveModel = createModel(model.capabilities(), "3.0", 200, 2000);

        assertFalse(checker.satisfiesResourceConstraints(expensiveModel, prompt),
            "Model exceeding maximum cost must not satisfy resource constraints"
        );
    }

    @Test
    void testSatisfiesResourceConstraintsReturnsFalseWhenLatencyExceedsMaximum() {
        Model slowModel = createModel(model.capabilities(), "1.0", 1000, 2000);

        assertFalse(checker.satisfiesResourceConstraints(slowModel, prompt),
            "Model exceeding maximum latency must not satisfy resource constraints"
        );
    }

    @Test
    void testSatisfiesResourceConstraintsThrowsWhenModelIsNull() {
        assertThrows(IllegalArgumentException.class,
            () -> checker.satisfiesResourceConstraints(null, prompt),
            "SatisfiesResourceConstraints must not accept null model"
        );
    }

    @Test
    void testSatisfiesResourceConstraintsThrowsWhenPromptIsNull() {
        assertThrows(IllegalArgumentException.class,
            () -> checker.satisfiesResourceConstraints(model, null),
            "SatisfiesResourceConstraints must not accept null prompt"
        );
    }
}