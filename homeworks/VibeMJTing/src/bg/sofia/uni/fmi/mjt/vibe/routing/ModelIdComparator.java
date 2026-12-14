package bg.sofia.uni.fmi.mjt.vibe.routing;

import bg.sofia.uni.fmi.mjt.vibe.entity.Model;

import java.util.Comparator;

public class ModelIdComparator implements Comparator<Model> {
    @Override
    public int compare(Model first, Model second) {
        return first.id().compareTo(second.id());
    }
}
