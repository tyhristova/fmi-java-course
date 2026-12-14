package bg.sofia.uni.fmi.mjt.vibe.api;

import bg.sofia.uni.fmi.mjt.vibe.entity.BatchAssignment;
import bg.sofia.uni.fmi.mjt.vibe.entity.CapabilityGap;
import bg.sofia.uni.fmi.mjt.vibe.entity.FleetStatistics;
import bg.sofia.uni.fmi.mjt.vibe.entity.Model;
import bg.sofia.uni.fmi.mjt.vibe.entity.Prompt;
import bg.sofia.uni.fmi.mjt.vibe.entity.RoutingResult;
import bg.sofia.uni.fmi.mjt.vibe.scoring.ScoringStrategy;

import java.util.List;

public interface VibeOrchestratorAPI {
    Model registerModel(Model model);

    Model deregisterModel(String modelId);

    RoutingResult route(Prompt prompt, ScoringStrategy strategy);

    List<Model> findEligibleModels(Prompt prompt);

    BatchAssignment routeBatch(List<Prompt> prompts, ScoringStrategy strategy);

    BatchAssignment routeBatchOptimal(List<Prompt> prompts, ScoringStrategy strategy);

    List<CapabilityGap> analyzeCapabilityGaps(List<Prompt> prompts, int limit);

    FleetStatistics getFleetStatistics(List<Prompt> observedPrompts);
}
