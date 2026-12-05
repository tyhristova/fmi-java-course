package bg.sofia.uni.fmi.mjt.asciiart.brightness;

import java.awt.Color;

public class LuminanceBrightness implements BrightnessConverter {
    private static final double RED_WEIGHT = 0.299;
    private static final double GREEN_WEIGHT = 0.587;
    private static final double BLUE_WEIGHT = 0.114;
    private static final int MAX_BRIGHTNESS = 255;

    @Override
    public int brightness(int rgb) {
        Color color = new Color(rgb);

        int red = color.getRed();
        int green = color.getGreen();
        int blue = color.getBlue();

        int luminance = (int) Math.round(RED_WEIGHT * red + GREEN_WEIGHT * green + BLUE_WEIGHT * blue);

        return Math.clamp(luminance, 0, MAX_BRIGHTNESS);
    }
}
