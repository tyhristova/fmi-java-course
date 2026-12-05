package bg.sofia.uni.fmi.mjt.tavern.guest;

public final class Cheater extends Guest {

    private static final int CHEATER_GET_DRUNK = 3;

    public Cheater(String name) {
        super(name);
    }

    @Override
    public boolean isDrunk() {
        return getRakiasDrunk() >= CHEATER_GET_DRUNK;
    }

    @Override
    public void onInsult() {
        escalateMood();
    }

    @Override
    public void onCheat() {
        calmDownMood();
    }

    @Override
    public void onOthersArgue(Guest victim) {
        //nothing happens
    }
}