package bg.sofia.uni.fmi.mjt.boardgames.analyzer;

import bg.sofia.uni.fmi.mjt.boardgames.model.BoardGame;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

public interface BoardGameAnalyzer {
    List<BoardGame> allGames();

    Set<String> allMechanics();

    List<BoardGame> findSuitableGames(
        int playerCount,
        int maxPlayTime,
        int youngestPlayerAge
    );

    List<BoardGame> topNMostOwnedGames(int n);

    Map<String, Double> averageRatingByDomain();

    Map<Integer, BoardGame> highestRatedGameByYear();

    Map<String, Map<String, Long>> mechanicFrequencyByDomain();

    List<BoardGame> findGames(
        Predicate<BoardGame> filter,
        Comparator<BoardGame> comparator
    );

    List<BoardGame> recommendSimilarGames(int gameId, int n);
}