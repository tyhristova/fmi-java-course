package bg.sofia.uni.fmi.mjt.asciiart.render;

import java.awt.Color;

public class AnsiColorCellRenderer implements CellRenderer {
    @Override
    public void appendCell(StringBuilder output, char symbol, int rgb) {
        if (output == null) {
            throw new IllegalArgumentException("Output must not be null");
        }

        Color color = new Color(rgb);

        int red = color.getRed();
        int green = color.getGreen();
        int blue = color.getBlue();

        output.append("\u001B[38;2;")
            .append(red)
            .append(';')
            .append(green)
            .append(';')
            .append(blue)
            .append('m')
            .append(symbol);
    }

    @Override
    public void endRow(StringBuilder output) {
        if (output == null) {
            throw new IllegalArgumentException("Output must not be null");
        }

        output.append("\u001B[0m");
    }
}
