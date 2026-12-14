package bg.sofia.uni.fmi.mjt.vibe.scoring;

import bg.sofia.uni.fmi.mjt.vibe.entity.Model;
import bg.sofia.uni.fmi.mjt.vibe.entity.Prompt;

public class FastestScoringStrategy implements ScoringStrategy {
    private static final double MILLIS_PER_SECOND = 1000.0;

    @Override
    public double score(Model model, Prompt prompt) {
        if (model == null) {
            throw new IllegalArgumentException("Model must not be null");
        }

        if (prompt == null) {
            throw new IllegalArgumentException("Prompt must not be null");
        }

        return 1 / (1 + model.latencyMillis() / MILLIS_PER_SECOND);
    }
}
