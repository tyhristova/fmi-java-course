package bg.sofia.uni.fmi.mjt.asciiart;

import bg.sofia.uni.fmi.mjt.asciiart.brightness.BrightnessConverter;
import bg.sofia.uni.fmi.mjt.asciiart.ramp.CharacterRamp;
import bg.sofia.uni.fmi.mjt.asciiart.render.CellRenderer;

import java.awt.Color;
import java.awt.image.BufferedImage;

public class DefaultAsciiArtConverter implements AsciiArtConverter {

    private static final int ASPECT_CORRECTION = 2;
    private static final int MAX_BRIGHTNESS = 255;

    private final BrightnessConverter brightnessConverter;
    private final CharacterRamp ramp;
    private final CellRenderer renderer;

    private record CellData(int averageRgb, int brightness) {
    }

    private record BrightnessRange(int min, int max) {
    }

    public DefaultAsciiArtConverter(BrightnessConverter brightnessConverter,
                                    CharacterRamp ramp,
                                    CellRenderer renderer) {
        if (brightnessConverter == null || ramp == null || renderer == null) {
            throw new IllegalArgumentException("Dependencies must not be null");
        }

        this.brightnessConverter = brightnessConverter;
        this.ramp = ramp;
        this.renderer = renderer;
    }

    @Override
    public String convert(BufferedImage image, int outputWidth) {
        if (image == null || outputWidth <= 0 || outputWidth > image.getWidth()) {
            throw new IllegalArgumentException("Invalid arguments");
        }

        int cellWidth = image.getWidth() / outputWidth;
        int cellHeight = cellWidth * ASPECT_CORRECTION;

        int cols = image.getWidth() / cellWidth;
        int rows = image.getHeight() / cellHeight;

        if (rows == 0) {
            return "";
        }

        CellData[][] cells = calculateCells(
            image, cellWidth, cellHeight, rows, cols
        );

        BrightnessRange range = calculateBrightnessRange(cells);

        return buildAsciiArt(cells, range);
    }

    private CellData[][] calculateCells(BufferedImage image, int cellWidth,
                                        int cellHeight, int rows, int cols) {
        CellData[][] cells = new CellData[rows][cols];

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                int startX = col * cellWidth;
                int startY = row * cellHeight;

                int averageRgb = calculateAverageRgb(
                    image, startX, startY, cellWidth, cellHeight
                );

                int brightness = brightnessConverter.brightness(averageRgb);
                cells[row][col] = new CellData(averageRgb, brightness);
            }
        }

        return cells;
    }

    private int calculateAverageRgb(BufferedImage image, int startX,
                                    int startY, int cellWidth, int cellHeight) {
        long redSum = 0;
        long greenSum = 0;
        long blueSum = 0;

        for (int y = startY; y < startY + cellHeight; y++) {
            for (int x = startX; x < startX + cellWidth; x++) {
                Color color = new Color(image.getRGB(x, y));

                redSum += color.getRed();
                greenSum += color.getGreen();
                blueSum += color.getBlue();
            }
        }

        long pixelCount = (long) cellWidth * cellHeight;

        int averageRed = (int) (redSum / pixelCount);
        int averageGreen = (int) (greenSum / pixelCount);
        int averageBlue = (int) (blueSum / pixelCount);

        return new Color(averageRed, averageGreen, averageBlue).getRGB();
    }

    private BrightnessRange calculateBrightnessRange(CellData[][] cells) {
        int min = MAX_BRIGHTNESS;
        int max = 0;

        for (CellData[] row : cells) {
            for (CellData cell : row) {
                min = Math.min(min, cell.brightness());
                max = Math.max(max, cell.brightness());
            }
        }

        return new BrightnessRange(min, max);
    }

    private String buildAsciiArt(CellData[][] cells, BrightnessRange range) {
        StringBuilder output = new StringBuilder();

        for (int row = 0; row < cells.length; row++) {
            for (CellData cell : cells[row]) {
                int brightness = stretchBrightness(cell.brightness(), range);
                char symbol = ramp.charFor(brightness);

                renderer.appendCell(output, symbol, cell.averageRgb());
            }

            renderer.endRow(output);

            if (row < cells.length - 1) {
                output.append('\n');
            }
        }

        return output.toString();
    }

    private int stretchBrightness(int brightness, BrightnessRange range) {
        if (range.min() == range.max()) {
            return brightness;
        }

        return (brightness - range.min()) * MAX_BRIGHTNESS / (range.max() - range.min());
    }
}