package bg.sofia.uni.fmi.mjt.vibe.scoring;

import bg.sofia.uni.fmi.mjt.vibe.entity.Model;
import bg.sofia.uni.fmi.mjt.vibe.entity.Prompt;

import static java.lang.Math.min;

public class BalancedScoringStrategy implements ScoringStrategy {
    private static final double MILLIS_PER_SECOND = 1000.0;

    private static final double COST_WEIGHT = 0.3;
    private static final double SPEED_WEIGHT = 0.2;
    private static final double QUALITY_WEIGHT = 0.3;
    private static final double HEADROOM_WEIGHT = 0.2;

    private static final double HEADROOM_FACTOR = 2.0;

    @Override
    public double score(Model model, Prompt prompt) {
        if (model == null) {
            throw new IllegalArgumentException("Model must not be null");
        }

        if (prompt == null) {
            throw new IllegalArgumentException("Prompt must not be null");
        }

        double costScore = 1 / (1 + model.costPerKToken().doubleValue());
        double speedScore = 1 / (1 + model.latencyMillis() / MILLIS_PER_SECOND);
        double qualityScore = model.qualityScore();
        double headroomScore = min(1, model.contextWindowTokens() / (HEADROOM_FACTOR * prompt.estimatedTokens()));

        return COST_WEIGHT * costScore
            + SPEED_WEIGHT * speedScore
            + QUALITY_WEIGHT * qualityScore
            + HEADROOM_WEIGHT * headroomScore;
    }
}
