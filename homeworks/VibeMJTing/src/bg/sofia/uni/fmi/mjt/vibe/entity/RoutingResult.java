package bg.sofia.uni.fmi.mjt.vibe.entity;

import java.util.List;

public record RoutingResult(Prompt prompt, Model chosenModel, double score, List<Model> alternatives) {
    public RoutingResult {
        if (prompt == null) {
            throw new IllegalArgumentException("Prompt must not be null");
        }

        if (chosenModel == null) {
            throw new IllegalArgumentException("Chosen model must not be null");
        }

        if (score < 0) {
            throw new IllegalArgumentException("Score must not be negative");
        }

        if (alternatives == null) {
            throw createAlternativesMustNotBeNull();
        }

        for (Model model : alternatives) {
            if (model == null) {
                throw new IllegalArgumentException("Alternatives must not contain null elements");
            }
        }

        alternatives = List.copyOf(alternatives);
    }

    private static IllegalArgumentException createAlternativesMustNotBeNull() {
        return new IllegalArgumentException("Alternatives must not be null");
    }
}
