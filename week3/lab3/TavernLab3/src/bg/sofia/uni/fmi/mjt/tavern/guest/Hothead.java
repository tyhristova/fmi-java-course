package bg.sofia.uni.fmi.mjt.tavern.guest;

public final class Hothead extends Guest {

    private static final int HOTHEAD_GET_DRUNK = 4;

    public Hothead(String name) {
        super(name);
    }

    @Override
    public boolean isDrunk() {
        return getRakiasDrunk() >= HOTHEAD_GET_DRUNK;
    }

    @Override
    public void onInsult() {
        setMood(Mood.BRAWLING);
    }

    @Override
    public void onCheat() {
        escalateMood();
        escalateMood();
    }

    @Override
    public void onOthersArgue(Guest victim) {
        victim.escalateMood();
    }
}