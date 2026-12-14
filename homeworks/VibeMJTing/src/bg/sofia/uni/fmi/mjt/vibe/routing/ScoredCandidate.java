package bg.sofia.uni.fmi.mjt.vibe.routing;

import bg.sofia.uni.fmi.mjt.vibe.entity.Model;
import bg.sofia.uni.fmi.mjt.vibe.entity.Prompt;

public record ScoredCandidate(Prompt prompt, Model model, double score) {
}
