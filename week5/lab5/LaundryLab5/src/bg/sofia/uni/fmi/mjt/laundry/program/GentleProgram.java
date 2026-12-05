package bg.sofia.uni.fmi.mjt.laundry.program;

import bg.sofia.uni.fmi.mjt.laundry.garment.Garment;

public class GentleProgram implements WashProgram<Garment> {
    private static final int GENTLE_TEMPERATURE = 30;

    public GentleProgram() {
    }

    @Override
    public int getTemperature() {
        return GENTLE_TEMPERATURE;
    }

    @Override
    public void wash(Garment garment) {
        if (garment == null) {
            throw new IllegalArgumentException("Garment must not be null");
        }
        garment.markClean();
    }
}
