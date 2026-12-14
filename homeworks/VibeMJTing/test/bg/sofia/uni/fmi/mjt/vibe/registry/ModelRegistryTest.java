package bg.sofia.uni.fmi.mjt.vibe.registry;

import bg.sofia.uni.fmi.mjt.vibe.entity.Capability;
import bg.sofia.uni.fmi.mjt.vibe.entity.Model;
import bg.sofia.uni.fmi.mjt.vibe.exceptions.ModelAlreadyExistsException;
import bg.sofia.uni.fmi.mjt.vibe.exceptions.ModelNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ModelRegistryTest {
    private ModelRegistry modelRegistry;
    private Model model;

    @BeforeEach
    void setUp() {
        modelRegistry = new ModelRegistry();

        model = new Model(
            "12345", Set.of(Capability.CODING, Capability.MULTILINGUAL), new BigDecimal("1.0"),
            1, 1, 0.5, 20
        );
    }

    @Test
    void testRegisterModelRegistersModelSuccessfully() {
        assertEquals(model, modelRegistry.registerModel(model), "RegisterModel must return the same model");
        assertTrue(modelRegistry.getModels().contains(model), "Registry must contain the registered model");
        assertEquals(1, modelRegistry.getModels().size(), "Registy must contain exactly one model");
    }

    @Test
    void testRegisterModelThrowsWhenModelIsNull() {
        assertThrows(IllegalArgumentException.class,
            () -> modelRegistry.registerModel(null),
            "RegisterModel must not accept null model"
        );
    }

    @Test
    void testRegisterModelThrowsWhenModelAlreadyExists() {
        modelRegistry.registerModel(model);

        assertThrows(ModelAlreadyExistsException.class,
            () -> modelRegistry.registerModel(model),
            "RegisterModel must reject repetitive adding of models"
        );
    }

    @Test
    void testDeregisterModelRemovesModelSuccessfully() {
        modelRegistry.registerModel(model);

        assertEquals(model, modelRegistry.deregisterModel(model.id()), "DeregisterModel must return the same object");
        assertFalse(modelRegistry.getModels().contains(model), "Registry must not contain the deregistered model");
        assertEquals(0, modelRegistry.getModels().size(), "Registry must be empty");
    }

    @Test
    void testDeregisterModelThrowsWhenModelIdIsNull() {
        assertThrows(IllegalArgumentException.class,
            () -> modelRegistry.deregisterModel(null),
            "DeregisterModel must not accept null ID"
        );
    }

    @Test
    void testDeregisterModelThrowsWhenModelIdIsBlank() {
        assertThrows(IllegalArgumentException.class,
            () -> modelRegistry.deregisterModel("   "),
            "DeregisterModel must not accept blank ID"
        );
    }

    @Test
    void testDeregisterModelThrowsWhenModelDoesNotExist() {
        assertThrows(ModelNotFoundException.class,
            () -> modelRegistry.deregisterModel(model.id()),
            "DeregisterModel must not accept unregistered IDs"
        );
    }

    @Test
    void testGetModelsReturnsEmptyCollectionWhenRegistryIsEmpty() {
        assertTrue(modelRegistry.getModels().isEmpty(), "Registry must be empty");
    }

    @Test
    void testGetModelsReturnsUnmodifiableCollection() {
        assertThrows(UnsupportedOperationException.class,
            () -> modelRegistry.getModels().add(model),
            "GetModels must return unmodifiable collection"
        );
    }
}
