package bg.sofia.uni.fmi.mjt.parking.vehicle;

public class Jeep implements Vehicle{
    private final LicensePlate licensePlate;

    public Jeep(LicensePlate licensePlate) {
        this.licensePlate = licensePlate;
    }

    @Override
    public LicensePlate getLicensePlate() {
        return licensePlate;
    }

    @Override
    public int getSurcharge() {
        return 20;
    }
}
