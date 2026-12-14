package bg.sofia.uni.fmi.mjt.vibe.registry;

import bg.sofia.uni.fmi.mjt.vibe.entity.Model;
import bg.sofia.uni.fmi.mjt.vibe.exceptions.ModelAlreadyExistsException;
import bg.sofia.uni.fmi.mjt.vibe.exceptions.ModelNotFoundException;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class ModelRegistry {
    private final Map<String, Model> models = new HashMap<>();

    public Model registerModel(Model model) {
        if (model == null) {
            throw new IllegalArgumentException("Model must not be null");
        }

        if (models.putIfAbsent(model.id(), model) != null) {
            throw new ModelAlreadyExistsException("Model already exists");
        }

        return model;
    }

    public Model deregisterModel(String modelId) {
        if (modelId == null || modelId.isBlank()) {
            throw new IllegalArgumentException("Invalid model ID");
        }

        Model removedModel = models.remove(modelId);

        if (removedModel == null) {
            throw new ModelNotFoundException("No such model exists");
        }

        return removedModel;
    }

    public Collection<Model> getModels() {
        return Collections.unmodifiableCollection(models.values());
    }
}
