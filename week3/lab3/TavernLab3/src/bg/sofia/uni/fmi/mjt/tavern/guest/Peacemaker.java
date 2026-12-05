package bg.sofia.uni.fmi.mjt.tavern.guest;

public final class Peacemaker extends Guest {
    public static final int PEACEMAKER_GET_DRUNK = 5;

    public Peacemaker(String name) {
        super(name);
    }

    @Override
    public boolean isDrunk() {
        return getRakiasDrunk() >= PEACEMAKER_GET_DRUNK;
    }

    @Override
    public void onInsult() {
        //nothing happens
    }

    @Override
    public void onCheat() {
        //nothing happens
    }

    @Override
    public void onOthersArgue(Guest victim) {
        victim.calmDownMood();
    }
}
