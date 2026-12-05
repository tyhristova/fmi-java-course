package bg.sofia.uni.fmi.mjt.laundry.basket;

import bg.sofia.uni.fmi.mjt.laundry.exception.BasketOverloadedException;
import bg.sofia.uni.fmi.mjt.laundry.exception.EmptyBasketException;
import bg.sofia.uni.fmi.mjt.laundry.garment.Garment;

import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Deque;
import java.util.Iterator;

public class LaundryBasket<G extends Garment> implements Iterable<G> {
    private final String owner;
    private final double capacityKg;
    private final Deque<G> stack;

    public LaundryBasket(String owner, double capacityKg) {
        if (owner == null || owner.isBlank()
            || capacityKg <= 0) {
            throw new IllegalArgumentException("Invalid arguments");
        }
        this.owner = owner;
        this.capacityKg = capacityKg;
        this.stack = new ArrayDeque<>();
    }

    public String getOwner() {
        return owner;
    }

    public double getCapacityKg() {
        return capacityKg;
    }

    public double getWeightKg() {
        double totalWeight = 0.0;
        for (G garment : stack) {
            totalWeight += garment.getWeightKg();
        }
        return totalWeight;
    }

    public int size() {
        return stack.size();
    }

    public void add(G garment) {
        if (garment == null) {
            throw new IllegalArgumentException("Garment must not be null");
        }

        if ((getWeightKg() + garment.getWeightKg()) > capacityKg) {
            throw new BasketOverloadedException("Total weight would exceed the capacity of the basket");
        }

        stack.push(garment);
    }

    public void addAll(Collection<? extends G> garments) {
        if (garments == null) {
            throw new IllegalArgumentException("Invalid argument");
        }

        for (G garment : garments) {
            if (garment == null) {
                throw new IllegalArgumentException("Invalid argument");
            }
        }

        if ((getWeightKg() + getWeightKg(garments)) > capacityKg) {
            throw new BasketOverloadedException("Total weight would exceed the capacity of the basket");
        }

        for (G garment : garments) {
            stack.push(garment);
        }
    }

    public int moveAllTo(LaundryBasket<? super G> other) {
        if (other == null || other == this) {
            throw new IllegalArgumentException("Invalid argument");
        }

        if ((getWeightKg() + other.getWeightKg()) > other.getCapacityKg()) {
            throw new BasketOverloadedException("Total weight would exceed the capacity of the basket");
        }

        int movedCount = 0;
        Iterator<G> bottomToTop = this.stack.descendingIterator();
        while (bottomToTop.hasNext()) {
            G garment = bottomToTop.next();
            other.add(garment);
            movedCount++;
        }
        stack.clear();

        return movedCount;
    }

    public G takeTop() {
        if (stack.isEmpty()) {
            throw new EmptyBasketException("Basket is empty");
        }
        return stack.pop();
    }

    @Override
    public Iterator<G> iterator() {
        return stack.iterator();
    }

    private double getWeightKg(Collection<? extends G> garments) {
        double totalWeight = 0.0;
        for (G garment : garments) {
            totalWeight += garment.getWeightKg();
        }
        return totalWeight;
    }
}