package bg.sofia.uni.fmi.mjt.asciiart.brightness;

import org.junit.jupiter.api.Test;

import java.awt.Color;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LuminanceBrightnessTest {

    private final BrightnessConverter converter = new LuminanceBrightness();

    @Test
    void testBrightnessWithBlackPixelReturnsZero() {
        int rgb = Color.BLACK.getRGB();

        int actualBrightness = converter.brightness(rgb);

        assertEquals(0, actualBrightness, "Black pixel should have zero brightness");
    }

    @Test
    void testBrightnessWithWhitePixelReturns255() {
        int rgb = Color.WHITE.getRGB();

        int actualBrightness = converter.brightness(rgb);

        assertEquals(255, actualBrightness, "White pixel should have maximum brightness");
    }

    @Test
    void testBrightnessWithRedPixelReturns76() {
        int rgb = Color.RED.getRGB();

        int actualBrightness = converter.brightness(rgb);

        assertEquals(76, actualBrightness, "Red pixel should have brightness 76");
    }

    @Test
    void testBrightnessWithGreenPixelReturns150() {
        int rgb = Color.GREEN.getRGB();

        int actualBrightness = converter.brightness(rgb);

        assertEquals(150, actualBrightness, "Green pixel should have brightness 150");
    }

    @Test
    void testBrightnessWithBluePixelReturns29() {
        int rgb = Color.BLUE.getRGB();

        int actualBrightness = converter.brightness(rgb);

        assertEquals(29, actualBrightness, "Blue pixel should have brightness 29");
    }

    @Test
    void testBrightnessWithGrayPixelReturns128() {
        int rgb = Color.GRAY.getRGB();

        int actualBrightness = converter.brightness(rgb);

        assertEquals(128, actualBrightness, "Gray pixel should have brightness 128");
    }

    @Test
    void testBrightnessWithMixedColorReturnsRoundedLuminance() {
        int rgb = new Color(100, 150, 50).getRGB();

        int actualBrightness = converter.brightness(rgb);

        assertEquals(124, actualBrightness, "Mixed RGB color should produce correctly rounded luminance");
    }

    @Test
    void testBrightnessIgnoresAlphaChannel() {
        int transparentRed = new Color(255, 0, 0, 0).getRGB();
        int opaqueRed = new Color(255, 0, 0, 255).getRGB();

        int transparentBrightness = converter.brightness(transparentRed);
        int opaqueBrightness = converter.brightness(opaqueRed);

        assertEquals(76, transparentBrightness, "Transparent red pixel should have brightness 76");
        assertEquals(opaqueBrightness, transparentBrightness, "Alpha channel should not affect brightness");
    }
}