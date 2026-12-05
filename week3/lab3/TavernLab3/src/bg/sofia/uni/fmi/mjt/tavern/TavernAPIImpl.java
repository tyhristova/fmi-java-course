package bg.sofia.uni.fmi.mjt.tavern;

import bg.sofia.uni.fmi.mjt.tavern.event.Cheat;
import bg.sofia.uni.fmi.mjt.tavern.event.Drink;
import bg.sofia.uni.fmi.mjt.tavern.event.Event;
import bg.sofia.uni.fmi.mjt.tavern.event.Insult;
import bg.sofia.uni.fmi.mjt.tavern.event.Leave;
import bg.sofia.uni.fmi.mjt.tavern.event.Pay;
import bg.sofia.uni.fmi.mjt.tavern.exception.BannedGuestException;
import bg.sofia.uni.fmi.mjt.tavern.exception.BrawlException;
import bg.sofia.uni.fmi.mjt.tavern.exception.CheatingException;
import bg.sofia.uni.fmi.mjt.tavern.exception.GuestAlreadyInsideException;
import bg.sofia.uni.fmi.mjt.tavern.exception.InsultException;
import bg.sofia.uni.fmi.mjt.tavern.exception.NoSuchGuestException;
import bg.sofia.uni.fmi.mjt.tavern.exception.ProvocationException;
import bg.sofia.uni.fmi.mjt.tavern.exception.UnpaidTabException;
import bg.sofia.uni.fmi.mjt.tavern.guest.Guest;
import bg.sofia.uni.fmi.mjt.tavern.guest.Mood;

import java.util.Arrays;

public final class TavernAPIImpl implements TavernAPI {
    private static final int INITIAL_GUESTS_SIZE = 10;

    private final int rakiaPrice;

    private Guest[] guestsInside;
    private Guest[] bannedGuests;

    private int insideCount;
    private int bannedCount;

    public TavernAPIImpl(int rakiaPrice) {
        if (rakiaPrice <= 0) {
            throw new IllegalArgumentException("Price must be a positive number!");
        }
        this.rakiaPrice = rakiaPrice;

        this.insideCount = 0;
        this.bannedCount = 0;

        guestsInside = new Guest[INITIAL_GUESTS_SIZE];
        bannedGuests = new Guest[INITIAL_GUESTS_SIZE];
    }

    @Override
    public void admit(Guest guest) {
        if (guest == null) {
            throw new IllegalArgumentException("Invalid argument");
        }

        if (isBanned(guest.getName())) {
            throw new BannedGuestException("Guest is banned");
        }

        if (isInside(guest.getName())) {
            throw new GuestAlreadyInsideException("Guest is already inside");
        }

        if (insideCount == guestsInside.length) {
            guestsInside = Arrays.copyOf(guestsInside, guestsInside.length * 2);
        }

        guest.reset();
        guestsInside[insideCount++] = guest;
    }

    @Override
    public void handle(Event event) throws BrawlException, UnpaidTabException {

        if (event == null) {
            throw new IllegalArgumentException("Event cannot be null");
        }

        switch (event) {
            case Drink drink -> handleDrink(drink);
            case Pay pay -> handlePay(pay);
            case Leave leave -> handleLeave(leave);
            case Insult insult -> handleInsult(insult);
            case Cheat cheat -> handleCheat(cheat);
        }
    }

    private void handleCheat(Cheat cheat) throws BrawlException {
        handleProvocation(cheat.cheater(), cheat.victim(), false);
    }

    private void handleInsult(Insult insult) throws BrawlException {
        handleProvocation(insult.from(), insult.to(), true);
    }

    private void handleProvocation(String aggressorName, String victimName, boolean isInsult) throws BrawlException {
        Guest aggressor = findGuestOrThrow(aggressorName);
        Guest victim = findGuestOrThrow(victimName);

        Mood previousMood = victim.getMood();

        if (isInsult) {
            victim.onInsult();
        } else {
            victim.onCheat();
        }

        boolean gotWorse = victim.getMood().ordinal() > previousMood.ordinal();

        if (victim.isDrunk() && gotWorse) {
            victim.escalateMood();
        }

        for (int i = 0; i < insideCount; i++) {
            Guest bystander = guestsInside[i];

            if (bystander != aggressor && bystander != victim) {
                bystander.onOthersArgue(victim);
            }
        }

        if (victim.getMood() == Mood.BRAWLING) {
            banGuest(aggressor);
            banGuest(victim);

            removeGuest(aggressorName);
            removeGuest(victimName);

            ProvocationException cause = isInsult ? new InsultException("Insult caused a brawl") :
                new CheatingException("Cheating caused a brawl");

            throw new BrawlException("A brawl occurred", cause);
        }
    }

    private void handleLeave(Leave leave) throws UnpaidTabException {
        Guest guest = findGuestOrThrow(leave.guest());

        boolean hasUnpaidTab = guest.getUnpaidTab() > 0;

        removeGuest(leave.guest());

        if (hasUnpaidTab) {
            banGuest(guest);
            throw new UnpaidTabException("Guest left without paying the tab");
        }
    }

    private void handlePay(Pay pay) {
        Guest guest = findGuestOrThrow(pay.guest());
        guest.pay(pay.amount());
    }

    private void handleDrink(Drink drink) {
        Guest guest = findGuestOrThrow(drink.guest());
        guest.drink(drink.rakias(), rakiaPrice);
    }

    @Override
    public Mood moodOf(String name) {
        validateName(name);
        Guest guest = findGuestOrThrow(name);
        return guest.getMood();
    }

    @Override
    public int tabOf(String name) {
        validateName(name);
        Guest guest = findGuestOrThrow(name);
        return guest.getUnpaidTab();
    }

    @Override
    public String[] guestsInside() {
        String[] names = new String[insideCount];

        for (int i = 0; i < insideCount; i++) {
            names[i] = guestsInside[i].getName();
        }

        return names;
    }

    @Override
    public String[] bannedGuests() {
        String[] names = new String[bannedCount];

        for (int i = 0; i < bannedCount; i++) {
            names[i] = bannedGuests[i].getName();
        }

        return names;
    }

    private boolean isBanned(String guestName) {
        for (int i = 0; i < bannedCount; i++) {
            if (bannedGuests[i].getName().equals(guestName)) {
                return true;
            }
        }

        return false;
    }

    private boolean isInside(String guestName) {
        for (int i = 0; i < insideCount; i++) {
            if (guestsInside[i].getName().equals(guestName)) {
                return true;
            }
        }
        return false;
    }

    private void validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Invalid argument");
        }
    }

    private Guest findGuest(String name) {
        for (int i = 0; i < insideCount; i++) {
            if (guestsInside[i].getName().equals(name)) {
                return guestsInside[i];
            }
        }

        return null;
    }

    private Guest findGuestOrThrow(String name) {
        Guest guest = findGuest(name);

        if (guest == null) {
            throw new NoSuchGuestException("Guest is not inside");
        }

        return guest;
    }

    private void removeGuest(String name) {
        for (int i = 0; i < insideCount; i++) {
            if (guestsInside[i].getName().equals(name)) {

                for (int j = i; j < insideCount - 1; j++) {
                    guestsInside[j] = guestsInside[j + 1];
                }

                guestsInside[--insideCount] = null;
                return;
            }
        }
    }

    private void banGuest(Guest guest) {
        if (isBanned(guest.getName())) {
            return;
        }

        if (bannedCount == bannedGuests.length) {
            bannedGuests = Arrays.copyOf(bannedGuests, bannedGuests.length * 2);
        }

        bannedGuests[bannedCount++] = guest;
    }
}