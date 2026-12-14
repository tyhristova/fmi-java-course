package bg.sofia.uni.fmi.mjt.vibe.routing;

import java.util.Comparator;

public class ScoredCandidateComparator implements Comparator<ScoredCandidate> {
    @Override
    public int compare(ScoredCandidate first, ScoredCandidate second) {
        int scoreComparison = Double.compare(second.score(), first.score());

        if (scoreComparison != 0) {
            return scoreComparison;
        }

        int promptComparison = first.prompt().id().compareTo(second.prompt().id());

        if (promptComparison != 0) {
            return promptComparison;
        }

        return first.model().id().compareTo(second.model().id());
    }
}
