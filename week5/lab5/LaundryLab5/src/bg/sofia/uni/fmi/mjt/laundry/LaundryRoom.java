package bg.sofia.uni.fmi.mjt.laundry;

import bg.sofia.uni.fmi.mjt.laundry.basket.LaundryBasket;
import bg.sofia.uni.fmi.mjt.laundry.exception.AlreadyQueuedException;
import bg.sofia.uni.fmi.mjt.laundry.exception.EmptyQueueException;
import bg.sofia.uni.fmi.mjt.laundry.garment.Garment;
import bg.sofia.uni.fmi.mjt.laundry.program.WashProgram;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public class LaundryRoom implements LaundryRoomAPI {
    private final Deque<WashJob<?>> queue;
    private final Map<String, Integer> spentTokensPerOwner;

    public LaundryRoom() {
        this.queue = new ArrayDeque<>();
        this.spentTokensPerOwner = new HashMap<>();
    }

    @Override
    public <G extends Garment> WashJob<G> scheduleWash(LaundryBasket<G> basket, WashProgram<? super G> program) {
        if (basket == null || program == null
            || basket.size() == 0) {
            throw new IllegalArgumentException("Invalid arguments");
        }

        for (WashJob<?> washJob : queue) {
            if (washJob.basket() == basket) {
                throw new AlreadyQueuedException("Basket is already in queue");
            }
        }

        WashJob<G> washJobToAdd = new WashJob<>(basket, program);
        queue.offer(washJobToAdd);

        return washJobToAdd;
    }

    @Override
    public boolean cancelWash(LaundryBasket<?> basket) {
        if (basket == null) {
            throw new IllegalArgumentException("Invalid argument");
        }

        Iterator<WashJob<?>> iterator = queue.iterator();
        while (iterator.hasNext()) {
            WashJob<?> washJob = iterator.next();

            if (washJob.basket() == basket) {
                iterator.remove();
                return true;
            }
        }

        return false;
    }

    @Override
    public WashJob<?> runNext() {
        if (queue.isEmpty()) {
            throw new EmptyQueueException("Queue is empty");
        }

        WashJob<?> washJobToRun = queue.remove();
        washJobToRun.wash();

        String owner = washJobToRun.basket().getOwner();
        spentTokensPerOwner.put(owner, spentTokensPerOwner.getOrDefault(owner, 0) + 1);

        return washJobToRun;
    }

    @Override
    public List<WashJob<?>> getScheduledWashes() {
        return List.copyOf(queue);
    }

    @Override
    public int getTokensSpent(String owner) {
        if (owner == null || owner.isBlank()) {
            throw new IllegalArgumentException("Invalid argument");
        }

        return spentTokensPerOwner.getOrDefault(owner, 0);
    }
}
