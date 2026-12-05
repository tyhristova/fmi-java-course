package bg.sofia.uni.fmi.mjt.parking.vehicle;

import java.util.Objects;

public class LicensePlate {
    private final String number;

    public static LicensePlate parse(String text){
        String normalizedText = LicensePlate.normalize(text);
        if(normalizedText == null) return null;
        if(!LicensePlate.validate(normalizedText)) return null;
        return new LicensePlate(normalizedText);
    }

    private LicensePlate(String validText) {
        this.number = validText;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof LicensePlate other)) {
            return false;
        }

        return number.equals(other.number);
    }

    @Override
    public int hashCode() {
        return Objects.hash(number);
    }

    private static String normalize(String text) {
        if(text == null) return null;

        StringBuilder normal = new StringBuilder();
        for(int i = 0; i < text.length(); i++) {
            char ch = Character.toUpperCase(text.charAt(i));
            if(ch == ' ' || ch == '-') continue;

            ch = toLatin(ch);

            normal.append(ch);
        }

        return normal.toString();
    }

    private static boolean validate(String text) {
        if (text == null) {
            return false;
        }

        if (text.length() < 6 || text.length() > 8) {
            return false;
        }

        int idx = 0;
        while (idx < text.length() && isValidLetter(text.charAt(idx))) {
            idx++;
        }

        if (idx < 1 || idx > 2) {
            return false;
        }

        for (int i = 0; i < 4; i++) {
            if (idx >= text.length() ||
                text.charAt(idx) < '0' || text.charAt(idx) > '9') {
                return false;
            }
            idx++;
        }

        int lastLetters = 0;

        while (idx < text.length() && isValidLetter(text.charAt(idx))) {
            lastLetters++;
            idx++;
        }

        return idx == text.length() && (lastLetters == 1 || lastLetters == 2);
    }

    private static char toLatin(char ch) {
        return switch (ch) {
            case 'А' -> 'A';
            case 'В' -> 'B';
            case 'Е' -> 'E';
            case 'К' -> 'K';
            case 'М' -> 'M';
            case 'Н' -> 'H';
            case 'О' -> 'O';
            case 'Р' -> 'P';
            case 'С' -> 'C';
            case 'Т' -> 'T';
            case 'У' -> 'Y';
            case 'Х' -> 'X';
            default -> ch;
        };
    }

    private static boolean isValidLetter(char ch) {
        return "ABEKMHOPCTYX".indexOf(ch) != -1;
    }

    @Override
    public String toString() {
        return number;
    }
}