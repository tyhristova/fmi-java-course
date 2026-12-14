package bg.sofia.uni.fmi.mjt.vibe;

import bg.sofia.uni.fmi.mjt.vibe.analysis.FleetAnalyzer;
import bg.sofia.uni.fmi.mjt.vibe.api.VibeOrchestratorAPI;
import bg.sofia.uni.fmi.mjt.vibe.entity.BatchAssignment;
import bg.sofia.uni.fmi.mjt.vibe.entity.CapabilityGap;
import bg.sofia.uni.fmi.mjt.vibe.entity.FleetStatistics;
import bg.sofia.uni.fmi.mjt.vibe.entity.Model;
import bg.sofia.uni.fmi.mjt.vibe.entity.Prompt;
import bg.sofia.uni.fmi.mjt.vibe.entity.RoutingResult;
import bg.sofia.uni.fmi.mjt.vibe.registry.ModelRegistry;
import bg.sofia.uni.fmi.mjt.vibe.routing.EligibilityChecker;
import bg.sofia.uni.fmi.mjt.vibe.routing.ModelIdComparator;
import bg.sofia.uni.fmi.mjt.vibe.routing.ModelRouter;
import bg.sofia.uni.fmi.mjt.vibe.scoring.ScoringStrategy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class VibeOrchestrator implements VibeOrchestratorAPI {
    private final ModelRegistry registry = new ModelRegistry();
    private final EligibilityChecker eligibilityChecker = new EligibilityChecker();
    private final ModelRouter modelRouter = new ModelRouter();
    private final FleetAnalyzer fleetAnalyzer = new FleetAnalyzer();

    @Override
    public Model registerModel(Model model) {
        return registry.registerModel(model);
    }

    @Override
    public Model deregisterModel(String modelId) {
        return registry.deregisterModel(modelId);
    }

    @Override
    public RoutingResult route(Prompt prompt, ScoringStrategy strategy) {
        return modelRouter.route(registry.getModels(), prompt, strategy);
    }

    @Override
    public List<Model> findEligibleModels(Prompt prompt) {
        if (prompt == null) {
            throw new IllegalArgumentException("Prompt must not be null");
        }

        List<Model> eligibleModels = new ArrayList<>();

        for (Model model : registry.getModels()) {
            if (eligibilityChecker.isEligible(model, prompt)) {
                eligibleModels.add(model);
            }
        }

        eligibleModels.sort(new ModelIdComparator());
        return Collections.unmodifiableList(eligibleModels);
    }

    @Override
    public BatchAssignment routeBatch(List<Prompt> prompts, ScoringStrategy strategy) {
        return modelRouter.routeBatch(registry.getModels(), prompts, strategy);
    }

    @Override
    public BatchAssignment routeBatchOptimal(List<Prompt> prompts, ScoringStrategy strategy) {
        throw new UnsupportedOperationException("Optimal batch routing is not implemented");
    }

    @Override
    public List<CapabilityGap> analyzeCapabilityGaps(List<Prompt> prompts, int limit) {
        return fleetAnalyzer.analyzeCapabilityGaps(registry.getModels(), prompts, limit);
    }

    @Override
    public FleetStatistics getFleetStatistics(List<Prompt> observedPrompts) {
        return fleetAnalyzer.getFleetStatistics(registry.getModels(), observedPrompts);
    }
}
