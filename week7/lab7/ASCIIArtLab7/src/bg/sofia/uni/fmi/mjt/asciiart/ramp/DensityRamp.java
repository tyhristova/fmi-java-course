package bg.sofia.uni.fmi.mjt.asciiart.ramp;

public class DensityRamp implements CharacterRamp {
    private static final String RAMP = " .:-=+*#%@";
    private static final int MAX_BRIGHTNESS = 255;

    private final boolean inverted;

    public DensityRamp() {
        this.inverted = false;
    }

    public DensityRamp(boolean inverted) {
        this.inverted = inverted;
    }

    @Override
    public char charFor(int brightness) {
        if (brightness < 0 || brightness > MAX_BRIGHTNESS) {
            throw new IllegalArgumentException("Brightness is outside [0, 255]");
        }

        double adjustedBrightness = inverted ? brightness : MAX_BRIGHTNESS - brightness;
        int index = (int) (adjustedBrightness / MAX_BRIGHTNESS * (RAMP.length() - 1));

        return RAMP.charAt(index);
    }
}
