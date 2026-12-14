package bg.sofia.uni.fmi.mjt.boardgames.analyzer;

import bg.sofia.uni.fmi.mjt.boardgames.model.BoardGame;

import org.junit.jupiter.api.Test;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class BoardGameAnalyzerImplTest {

    private final BoardGame catan = new BoardGame(
        1, "Catan", 2020, 3, 4, 60, 10,
        100, 8.0, 20, 2.0, 100,
        Set.of("Dice", "Trading"),
        Set.of("Strategy", "Family")
    );

    private final BoardGame azul = new BoardGame(
        2, "Azul", 2020, 2, 4, 45, 8,
        200, 9.0, 10, 2.0, 150,
        Set.of("Dice", "Tiles"),
        Set.of("Family")
    );

    private final BoardGame dixit = new BoardGame(
        3, "Dixit", 2021, 3, 6, 90, 12,
        50, 7.0, 30, 1.0, 200,
        Set.of("Story"),
        Set.of("Party")
    );

    private final BoardGame noMechanics = new BoardGame(
        4, "No Mechanics", 2022, 2, 3, 30, 8,
        10, 6.0, 40, 1.0, 0,
        Set.of(),
        Set.of("EmptyDomain")
    );

    private final List<BoardGame> games =
        List.of(catan, azul, dixit, noMechanics);

    private final BoardGameAnalyzer analyzer =
        new BoardGameAnalyzerImpl(games);

    @Test
    void testAllGames() {
        assertEquals(games, analyzer.allGames());

        assertThrows(UnsupportedOperationException.class,
            () -> analyzer.allGames().clear());
    }

    @Test
    void testAllMechanics() {
        Set<String> expected =
            Set.of("Dice", "Trading", "Tiles", "Story");

        assertEquals(expected, analyzer.allMechanics());

        assertThrows(UnsupportedOperationException.class,
            () -> analyzer.allMechanics().add("New"));
    }

    @Test
    void testFindSuitableGames() {
        List<BoardGame> result =
            analyzer.findSuitableGames(2, 45, 8);

        assertEquals(List.of(azul, noMechanics), result);

        assertThrows(IllegalArgumentException.class,
            () -> analyzer.findSuitableGames(0, 45, 8));
    }

    @Test
    void testTopNMostOwnedGames() {
        assertEquals(
            List.of(dixit, azul),
            analyzer.topNMostOwnedGames(2)
        );

        assertTrue(analyzer.topNMostOwnedGames(0).isEmpty());

        assertEquals(4,
            analyzer.topNMostOwnedGames(10).size());

        assertThrows(IllegalArgumentException.class,
            () -> analyzer.topNMostOwnedGames(-1));
    }

    @Test
    void testAverageRatingByDomain() {
        Map<String, Double> averages =
            analyzer.averageRatingByDomain();

        assertEquals(8.0, averages.get("Strategy"), 0.0001);
        assertEquals(8.5, averages.get("Family"), 0.0001);
        assertEquals(7.0, averages.get("Party"), 0.0001);
        assertEquals(6.0, averages.get("EmptyDomain"), 0.0001);
    }

    @Test
    void testHighestRatedGameByYear() {
        Map<Integer, BoardGame> result =
            analyzer.highestRatedGameByYear();

        assertEquals(azul, result.get(2020));
        assertEquals(dixit, result.get(2021));
        assertEquals(noMechanics, result.get(2022));
    }

    @Test
    void testMechanicFrequencyByDomain() {
        Map<String, Map<String, Long>> result =
            analyzer.mechanicFrequencyByDomain();

        assertEquals(
            Map.of("Dice", 1L, "Trading", 1L),
            result.get("Strategy")
        );

        assertEquals(
            Map.of("Dice", 2L, "Trading", 1L, "Tiles", 1L),
            result.get("Family")
        );

        assertTrue(result.get("EmptyDomain").isEmpty());
    }

    @Test
    void testFindGames() {
        List<BoardGame> result = analyzer.findGames(
            game -> game.ratingAverage() >= 8.0,
            Comparator.comparingInt(BoardGame::bggRank)
        );

        assertEquals(List.of(azul, catan), result);

        assertThrows(IllegalArgumentException.class,
            () -> analyzer.findGames(null,
                Comparator.comparingInt(BoardGame::bggRank)));
    }

    @Test
    void testRecommendSimilarGames() {
        List<BoardGame> result =
            analyzer.recommendSimilarGames(1, 3);

        assertEquals(List.of(azul), result);

        assertTrue(
            analyzer.recommendSimilarGames(1, 0).isEmpty()
        );

        assertThrows(IllegalArgumentException.class,
            () -> analyzer.recommendSimilarGames(999, 3));
    }
}
