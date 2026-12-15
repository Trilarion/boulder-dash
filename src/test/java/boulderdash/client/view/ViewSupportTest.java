package boulderdash.client.view;

import boulderdash.model.Direction;
import javafx.scene.input.KeyCode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Covers only what works without a running JavaFX application, which buttons and images need.
 */
class ViewSupportTest {

    @ParameterizedTest
    @EnumSource
    void arrowKeysAreDirections(Direction direction) {
        assertEquals(Optional.of(direction), ViewSupport.toDirection(KeyCode.valueOf(direction.name())));
    }

    @ParameterizedTest
    @EnumSource(value = KeyCode.class, names = {"SPACE", "SHIFT", "ENTER", "W", "KP_UP"})
    void otherKeysAreNoDirections(KeyCode key) {
        assertEquals(Optional.empty(), ViewSupport.toDirection(key));
    }

    @Test
    void missingImageIsNamed() {
        NullPointerException error = assertThrows(NullPointerException.class, () -> ViewSupport.loadImage("/missing.png"));

        assertTrue(error.getMessage().contains("/missing.png"));
    }
}
