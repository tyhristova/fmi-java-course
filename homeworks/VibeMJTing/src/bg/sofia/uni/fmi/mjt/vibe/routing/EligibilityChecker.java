package bg.sofia.uni.fmi.mjt.vibe.routing;

import bg.sofia.uni.fmi.mjt.vibe.entity.Model;
import bg.sofia.uni.fmi.mjt.vibe.entity.Prompt;

public class EligibilityChecker {
    public boolean isEligible(Model model, Prompt prompt) {
        return satisfiesResourceConstraints(model, prompt)
            && model.capabilities().containsAll(prompt.requiredCapabilities());
    }

    public boolean satisfiesResourceConstraints(Model model, Prompt prompt) {
        if (model == null) {
            throw new IllegalArgumentException("Model must not be null");
        }

        if (prompt == null) {
            throw new IllegalArgumentException("Prompt must not be null");
        }

        return model.contextWindowTokens() >= prompt.estimatedTokens()
            && model.costPerKToken().compareTo(prompt.maxCostPerKToken()) <= 0
            && model.latencyMillis() <= prompt.maxLatencyMillis();
    }
}
