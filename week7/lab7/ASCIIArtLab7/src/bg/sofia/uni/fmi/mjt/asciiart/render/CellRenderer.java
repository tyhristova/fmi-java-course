package bg.sofia.uni.fmi.mjt.asciiart.render;

public interface CellRenderer {
    void appendCell(StringBuilder output, char symbol, int rgb);

    default void endRow(StringBuilder output) {
        if (output == null) {
            throw new IllegalArgumentException("Output must not be null");
        }
    }
}