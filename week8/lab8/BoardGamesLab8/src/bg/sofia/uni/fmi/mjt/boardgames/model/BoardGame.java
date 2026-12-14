package bg.sofia.uni.fmi.mjt.boardgames.model;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

public record BoardGame(
    int id,
    String name,
    int yearPublished,
    int minPlayers,
    int maxPlayers,
    int playTime,
    int minAge,
    int usersRated,
    double ratingAverage,
    int bggRank,
    double complexityAverage,
    int ownedUsers,
    Set<String> mechanics,
    Set<String> domains
) {
    private static final int FIELDS_COUNT = 14;
    private static final String SEPARATOR = ";";
    private static final String VALUES_SEPARATOR = ",";
    private static final int SPLIT_LIMIT = -1;

    private static final int ID_INDEX = 0;
    private static final int NAME_INDEX = 1;
    private static final int YEAR_PUBLISHED_INDEX = 2;
    private static final int MIN_PLAYERS_INDEX = 3;
    private static final int MAX_PLAYERS_INDEX = 4;
    private static final int PLAY_TIME_INDEX = 5;
    private static final int MIN_AGE_INDEX = 6;
    private static final int USERS_RATED_INDEX = 7;
    private static final int RATING_AVERAGE_INDEX = 8;
    private static final int BGG_RANK_INDEX = 9;
    private static final int COMPLEXITY_AVERAGE_INDEX = 10;
    private static final int OWNED_USERS_INDEX = 11;
    private static final int MECHANICS_INDEX = 12;
    private static final int DOMAINS_INDEX = 13;

    private static final double MAX_RATING = 10.0;
    private static final double MAX_COMPLEXITY = 5.0;

    public static BoardGame of(String line) {
        String[] fields = splitFields(line);

        return new BoardGame(
            parsePositiveInt(fields[ID_INDEX], "ID"),
            parseName(fields[NAME_INDEX]),
            Integer.parseInt(fields[YEAR_PUBLISHED_INDEX].trim()),
            parseNonNegativeInt(fields[MIN_PLAYERS_INDEX]),
            parseNonNegativeInt(fields[MAX_PLAYERS_INDEX]),
            parseNonNegativeInt(fields[PLAY_TIME_INDEX]),
            parseNonNegativeInt(fields[MIN_AGE_INDEX]),
            parseNonNegativeInt(fields[USERS_RATED_INDEX]),
            parseAverage(fields[RATING_AVERAGE_INDEX], MAX_RATING),
            parsePositiveInt(fields[BGG_RANK_INDEX], "BGG rank"),
            parseAverage(fields[COMPLEXITY_AVERAGE_INDEX], MAX_COMPLEXITY),
            parseNonNegativeInt(fields[OWNED_USERS_INDEX]),
            parseValues(fields[MECHANICS_INDEX]),
            parseValues(fields[DOMAINS_INDEX])
        );
    }

    private static String[] splitFields(String line) {
        if (line == null || line.isBlank()) {
            throw new IllegalArgumentException("Line cannot be null or blank");
        }

        String[] fields = line.split(SEPARATOR, SPLIT_LIMIT);

        if (fields.length != FIELDS_COUNT) {
            throw new IllegalArgumentException(
                "Expected exactly " + FIELDS_COUNT + " fields"
            );
        }

        return fields;
    }

    private static String parseName(String value) {
        String name = value.trim();

        if (name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be blank");
        }

        return name;
    }

    private static int parsePositiveInt(String value, String fieldName) {
        int number = Integer.parseInt(value.trim());

        if (number <= 0) {
            throw new IllegalArgumentException(fieldName + " must be positive");
        }

        return number;
    }

    private static int parseNonNegativeInt(String value) {
        int number = Integer.parseInt(value.trim());

        if (number < 0) {
            throw new IllegalArgumentException("Numeric values cannot be negative");
        }

        return number;
    }

    private static double parseAverage(String value, double maxValue) {
        double number = Double.parseDouble(value.trim().replace(',', '.'));

        if (!Double.isFinite(number) || number < 0 || number > maxValue) {
            throw new IllegalArgumentException("Invalid average value");
        }

        return number;
    }

    private static Set<String> parseValues(String value) {
        return Arrays.stream(value.split(VALUES_SEPARATOR))
            .map(String::trim)
            .filter(element -> !element.isEmpty())
            .collect(Collectors.toSet());
    }
}
