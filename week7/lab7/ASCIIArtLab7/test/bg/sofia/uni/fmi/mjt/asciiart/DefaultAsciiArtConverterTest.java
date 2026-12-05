package bg.sofia.uni.fmi.mjt.asciiart;

import bg.sofia.uni.fmi.mjt.asciiart.brightness.LuminanceBrightness;
import bg.sofia.uni.fmi.mjt.asciiart.ramp.CharacterRamp;
import bg.sofia.uni.fmi.mjt.asciiart.ramp.DensityRamp;
import bg.sofia.uni.fmi.mjt.asciiart.render.AnsiColorCellRenderer;
import bg.sofia.uni.fmi.mjt.asciiart.render.PlainCellRenderer;

import org.junit.jupiter.api.Test;

import java.awt.Color;
import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DefaultAsciiArtConverterTest {
    @Test
    void constructorThrowsWhenBrightnessConverterIsNull() {
        assertThrows(IllegalArgumentException.class,
            () -> new DefaultAsciiArtConverter(null, new DensityRamp(), new PlainCellRenderer()),
            "Null brightness converter should be rejected"
        );
    }

    @Test
    void constructorThrowsWhenRampIsNull() {
        assertThrows(IllegalArgumentException.class,
            () -> new DefaultAsciiArtConverter(new LuminanceBrightness(), null, new PlainCellRenderer()),
            "Null character ramp should be rejected"
        );
    }

    @Test
    void constructorThrowsWhenRendererIsNull() {
        assertThrows(IllegalArgumentException.class,
            () -> new DefaultAsciiArtConverter(new LuminanceBrightness(), new DensityRamp(), null),
            "Null renderer should be rejected"
        );
    }

    @Test
    void convertThrowsWhenImageIsNull() {
        AsciiArtConverter converter = createPlainConverter();

        assertThrows(IllegalArgumentException.class,
            () -> converter.convert(null, 2),
            "Null image should be rejected"
        );
    }

    @Test
    void convertThrowsWhenOutputWidthIsZero() {
        AsciiArtConverter converter = createPlainConverter();
        BufferedImage image = createSolidImage(4, 4, Color.BLACK);

        assertThrows(IllegalArgumentException.class,
            () -> converter.convert(image, 0),
            "Zero output width should be rejected"
        );
    }

    @Test
    void convertThrowsWhenOutputWidthIsNegative() {
        AsciiArtConverter converter = createPlainConverter();
        BufferedImage image = createSolidImage(4, 4, Color.BLACK);

        assertThrows(IllegalArgumentException.class,
            () -> converter.convert(image, -1),
            "Negative output width should be rejected"
        );
    }

    @Test
    void convertThrowsWhenOutputWidthExceedsImageWidth() {
        AsciiArtConverter converter = createPlainConverter();
        BufferedImage image = createSolidImage(4, 4, Color.BLACK);

        assertThrows(IllegalArgumentException.class,
            () -> converter.convert(image, 5),
            "Output width greater than image width should be rejected"
        );
    }

    @Test
    void convertReturnsAtSignsForBlackImage() {
        AsciiArtConverter converter = createPlainConverter();
        BufferedImage image = createSolidImage(4, 4, Color.BLACK);

        String result = converter.convert(image, 2);

        assertEquals("@@", result,
            "Black image should produce two dense ASCII symbols"
        );
    }

    @Test
    void convertReturnsSpacesForWhiteImage() {
        AsciiArtConverter converter = createPlainConverter();
        BufferedImage image = createSolidImage(4, 4, Color.WHITE);

        String result = converter.convert(image, 2);

        assertEquals("  ", result,
            "White image should produce two spaces"
        );
    }

    @Test
    void convertPreservesBrightnessWhenAllCellsAreEqual() {
        AsciiArtConverter converter = createPlainConverter();
        BufferedImage image = createSolidImage(4, 4, Color.GRAY);

        String result = converter.convert(image, 2);

        assertEquals("==", result,
            "Equal cell brightness should remain unchanged"
        );
    }

    @Test
    void convertPreservesCellOrderAndSeparatesRowsWithNewline() {
        AsciiArtConverter converter = createPlainConverter();
        BufferedImage image = createSolidImage(4, 8, Color.WHITE);

        for (int y = 0; y < 4; y++) {
            for (int x = 0; x < 2; x++) {
                image.setRGB(x, y, Color.BLACK.getRGB());
            }
        }

        for (int y = 4; y < 8; y++) {
            for (int x = 2; x < 4; x++) {
                image.setRGB(x, y, Color.BLACK.getRGB());
            }
        }

        String result = converter.convert(image, 2);

        assertEquals("@ \n @", result,
            "Cells should preserve their positions without trailing newline"
        );
    }

    @Test
    void convertIgnoresIncompleteCellsAtImageEdges() {
        AsciiArtConverter converter = createPlainConverter();
        BufferedImage image = createSolidImage(5, 5, Color.BLACK);

        for (int y = 0; y < 5; y++) {
            image.setRGB(4, y, Color.WHITE.getRGB());
        }

        for (int x = 0; x < 5; x++) {
            image.setRGB(x, 4, Color.WHITE.getRGB());
        }

        String result = converter.convert(image, 2);

        assertEquals("@@", result,
            "Incomplete cells at image edges should be ignored"
        );
    }

    @Test
    void convertStretchesBrightnessAcrossAllCells() {
        BufferedImage image = createSolidImage(6, 4, Color.BLACK);

        for (int y = 0; y < 4; y++) {
            for (int x = 0; x < 6; x++) {
                int intensity = 50 + (x / 2) * 50;
                image.setRGB(x, y, new Color(
                    intensity, intensity, intensity).getRGB());
            }
        }

        CharacterRamp ramp = brightness -> switch (brightness) {
            case 0 -> '@';
            case 127 -> '=';
            case 255 -> ' ';
            default -> '?';
        };

        AsciiArtConverter converter = new DefaultAsciiArtConverter(
            new LuminanceBrightness(), ramp, new PlainCellRenderer());

        String result = converter.convert(image, 3);

        assertEquals("@= ", result,
            "Contrast stretching should map cell brightness to 0, 127 and 255"
        );
    }

    @Test
    void convertUsesAverageRgbColorForAnsiRendering() {
        BufferedImage image = createSolidImage(4, 4, Color.WHITE);

        for (int y = 0; y < 4; y++) {
            image.setRGB(0, y, Color.RED.getRGB());
            image.setRGB(1, y, Color.BLUE.getRGB());
        }

        AsciiArtConverter converter = new DefaultAsciiArtConverter(
            new LuminanceBrightness(),
            new DensityRamp(),
            new AnsiColorCellRenderer()
        );

        String result = converter.convert(image, 2);

        String expected = "\u001B[38;2;127;0;127m@" + "\u001B[38;2;255;255;255m " + "\u001B[0m";

        assertEquals(expected, result,
            "ANSI rendering should use the average RGB color of each cell"
        );
    }

    private AsciiArtConverter createPlainConverter() {
        return new DefaultAsciiArtConverter(
            new LuminanceBrightness(),
            new DensityRamp(),
            new PlainCellRenderer()
        );
    }

    private BufferedImage createSolidImage(int width, int height, Color color) {
        BufferedImage image = new BufferedImage(
            width, height, BufferedImage.TYPE_INT_RGB
        );

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                image.setRGB(x, y, color.getRGB());
            }
        }

        return image;
    }
}