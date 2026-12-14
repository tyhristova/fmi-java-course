package bg.sofia.uni.fmi.mjt.boardgames.analyzer;

import bg.sofia.uni.fmi.mjt.boardgames.model.BoardGame;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class BoardGameAnalyzerImpl implements BoardGameAnalyzer {
    private final List<BoardGame> games;

    public BoardGameAnalyzerImpl(List<BoardGame> games) {
        this.games = List.copyOf(games);
    }

    @Override
    public List<BoardGame> allGames() {
        return games;
    }

    @Override
    public Set<String> allMechanics() {
        return games.stream()
            .flatMap(game -> game.mechanics().stream())
            .collect(Collectors.toUnmodifiableSet());
    }

    @Override
    public List<BoardGame> findSuitableGames(int playerCount, int maxPlayTime, int youngestPlayerAge) {
        if (playerCount <= 0 || maxPlayTime <= 0 || youngestPlayerAge < 0) {
            throw new IllegalArgumentException("Invalid arguments");
        }

        return games.stream()
            .filter(game ->
                game.minPlayers() <= playerCount
                    && game.maxPlayers() >= playerCount
                    && game.playTime() <= maxPlayTime
                    && game.minAge() <= youngestPlayerAge
            )
            .sorted(Comparator.comparingInt(BoardGame::bggRank)
                .thenComparingInt(BoardGame::id))
            .toList();
    }

    @Override
    public List<BoardGame> topNMostOwnedGames(int n) {
        if (n < 0) {
            throw new IllegalArgumentException("N must not be negative");
        }

        return games.stream()
            .sorted(Comparator.comparingInt(BoardGame::ownedUsers)
                .reversed()
                .thenComparingInt(BoardGame::bggRank)
                .thenComparingInt(BoardGame::id))
            .limit(n)
            .toList();
    }

    @Override
    public Map<String, Double> averageRatingByDomain() {
        return games.stream()
            .flatMap(game -> game.domains().stream()
                .map(domain -> Map.entry(domain, game.ratingAverage())))
            .collect(Collectors.groupingBy(
                Map.Entry::getKey,
                Collectors.averagingDouble(Map.Entry::getValue)
            ));
    }

    @Override
    public Map<Integer, BoardGame> highestRatedGameByYear() {
        Comparator<BoardGame> comparator = Comparator
            .comparingDouble(BoardGame::ratingAverage)
            .thenComparingInt(BoardGame::usersRated)
            .thenComparing(Comparator.comparingInt(BoardGame::id).reversed());

        return games.stream()
            .collect(Collectors.groupingBy(
                BoardGame::yearPublished,
                Collectors.collectingAndThen(
                    Collectors.maxBy(comparator),
                    Optional::orElseThrow
                )
            ));
    }

    @Override
    public Map<String, Map<String, Long>> mechanicFrequencyByDomain() {
        return games.stream()
            .flatMap(game -> game.domains().stream()
                .map(domain -> Map.entry(domain, game)))
            .collect(Collectors.groupingBy(
                Map.Entry::getKey,
                Collectors.flatMapping(
                    entry -> entry.getValue().mechanics().stream(),
                    Collectors.groupingBy(
                        Function.identity(),
                        Collectors.counting()
                    )
                )
            ));
    }

    @Override
    public List<BoardGame> findGames(Predicate<BoardGame> filter, Comparator<BoardGame> comparator) {
        if (filter == null || comparator == null) {
            throw new IllegalArgumentException("Arguments must not be null");
        }

        return games.stream()
            .filter(filter)
            .sorted(comparator)
            .toList();
    }

    @Override
    public List<BoardGame> recommendSimilarGames(int gameId, int n) {
        if (n < 0) {
            throw new IllegalArgumentException("N must not be negative");
        }

        BoardGame referenceGame = games.stream()
            .filter(game -> game.id() == gameId)
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Game not found"));

        return games.stream()
            .filter(game -> game.id() != gameId)
            .map(game -> Map.entry(
                game,
                jaccardSimilarity(referenceGame.mechanics(), game.mechanics())
            ))
            .filter(entry -> entry.getValue() > 0.0)
            .sorted(
                Comparator.<Map.Entry<BoardGame, Double>>comparingDouble(
                        Map.Entry::getValue
                    )
                    .reversed()
                    .thenComparingInt(entry -> entry.getKey().bggRank())
                    .thenComparingInt(entry -> entry.getKey().id())
            )
            .limit(n)
            .map(Map.Entry::getKey)
            .toList();
    }

    private static double jaccardSimilarity(
        Set<String> first,
        Set<String> second
    ) {
        if (first.isEmpty() || second.isEmpty()) {
            return 0.0;
        }

        long intersection = first.stream()
            .filter(second::contains)
            .count();

        long union = first.size() + second.size() - intersection;

        return (double) intersection / union;
    }
}
