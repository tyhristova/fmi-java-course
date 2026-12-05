package bg.sofia.uni.fmi.mjt.tavern.guest;

public final class Drunkard extends Guest {

    private static final int DRUNKARD_GET_DRUNK = 2;

    public Drunkard(String name) {
        super(name);
    }

    @Override
    public boolean isDrunk() {
        return getRakiasDrunk() >= DRUNKARD_GET_DRUNK;
    }

    @Override
    public void onInsult() {
        escalateMood();
    }

    @Override
    public void onCheat() {
        //nothing happens
    }

    @Override
    public void onOthersArgue(Guest victim) {
        //nothing happens
    }
}
