package bg.sofia.uni.fmi.mjt.tavern.guest;

public abstract sealed class Guest permits Hothead, Cheater, Drunkard, Peacemaker {
    private final String name;
    private Mood mood;

    private int rakiasDrunk;
    private int unpaidTab;

    protected Guest(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Guest name cannot be null or blank");
        }
        this.name = name;
        reset();
    }

    public String getName() {
        return name;
    }

    public Mood getMood() {
        return mood;
    }

    public void setMood(Mood mood) {
        this.mood = mood;
    }

    public int getRakiasDrunk() {
        return rakiasDrunk;
    }

    public int getUnpaidTab() {
        return unpaidTab;
    }

    public void escalateMood() {
        mood = mood.escalate();
    }

    public void calmDownMood() {
        mood = mood.calmDown();
    }

    public void drink(int rakias, int price) {
        rakiasDrunk += rakias;
        unpaidTab += price * rakias;
    }

    public void pay(int amount) {
        unpaidTab -= amount;
        if (unpaidTab < 0) {
            unpaidTab = 0;
        }
    }

    public abstract boolean isDrunk();

    public abstract void onInsult();

    public abstract void onCheat();

    public abstract void onOthersArgue(Guest victim);

    public void reset() {
        this.mood = Mood.CALM;
        this.rakiasDrunk = 0;
        this.unpaidTab = 0;
    }
}

