package bg.sofia.uni.fmi.mjt.vibe.scoring;

import bg.sofia.uni.fmi.mjt.vibe.entity.Capability;
import bg.sofia.uni.fmi.mjt.vibe.entity.Model;
import bg.sofia.uni.fmi.mjt.vibe.entity.Prompt;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CheapestScoringStrategyTest {
    private static final double DELTA = 0.000001;

    private ScoringStrategy strategy;
    private Prompt prompt;

    @BeforeEach
    void setUp() {
        strategy = new CheapestScoringStrategy();

        prompt = new Prompt("prompt1", Set.of(Capability.CODING), 1000, new BigDecimal("5.0"), 5000);
    }

    private Model createModel(String costPerKToken) {
        return new Model(
            "model1", Set.of(Capability.CODING), new BigDecimal(costPerKToken), 1000, 2000, 0.8, 10
        );
    }

    @Test
    void testScoreThrowsWhenModelIsNull() {
        assertThrows(IllegalArgumentException.class,
            () -> strategy.score(null, prompt),
            "Score must reject null model"
        );
    }

    @Test
    void testScoreThrowsWhenPromptIsNull() {
        Model model = createModel("1.0");

        assertThrows(IllegalArgumentException.class,
            () -> strategy.score(model, null),
            "Score must reject null prompt"
        );
    }

    @Test
    void testScoreCalculatesCorrectly() {
        Model model = createModel("3.0");

        assertEquals(0.25, strategy.score(model, prompt), DELTA,
            "Score should be calculated according to the cost formula");
    }

    @Test
    void testScoreReturnsOneWhenCostIsZero() {
        Model model = createModel("0.0");

        assertEquals(1.0, strategy.score(model, prompt), DELTA,
            "Model with zero cost should receive the maximum score");
    }

    @Test
    void testScoreCalculatesCorrectlyWithFractionalCost() {
        Model model = createModel("0.25");

        assertEquals(0.8, strategy.score(model, prompt), DELTA,
            "Score should account for fractional cost"
        );
    }

    @Test
    void testScoreIsHigherForCheaperModel() {
        Model cheaperModel = createModel("0.5");
        Model expensiveModel = createModel("3.0");

        assertTrue(strategy.score(cheaperModel, prompt) > strategy.score(expensiveModel, prompt),
            "Cheaper model should receive a higher score"
        );
    }
}
