package bg.sofia.uni.fmi.mjt.laundry.garment;

public abstract class Garment {
    private final String brand;
    private final double weightKg;
    private boolean isClean;

    public Garment(String brand, double weightKg) {
        if (brand == null || brand.isBlank()
            || weightKg <= 0) {
            throw new IllegalArgumentException("Invalid arguments");
        }
        this.brand = brand;
        this.weightKg = weightKg;
        this.isClean = false;
    }

    public String getBrand() {
        return brand;
    }

    public double getWeightKg() {
        return weightKg;
    }

    public boolean isClean() {
        return isClean;
    }

    public void markClean() {
        isClean = true;
    }

}