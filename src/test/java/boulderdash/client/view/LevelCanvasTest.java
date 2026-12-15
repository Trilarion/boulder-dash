package boulderdash.client.view;

import boulderdash.model.Direction;
import boulderdash.model.Level;
import boulderdash.model.Position;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks the size only. What is painted cannot be read back without a running JavaFX application.
 */
class LevelCanvasTest {

    private final LevelCanvas canvas = new LevelCanvas();

    private void assertFits(Level level) {
        assertEquals(level.getWidth() * Sprites.SIZE, canvas.getWidth());
        assertEquals(level.getHeight() * Sprites.SIZE, canvas.getHeight());
    }

    @Test
    void takesTheSizeOfTheLevel() {
        Level wide = new Level(5, 2);
        canvas.draw(wide, Direction.LEFT, 0);
        assertFits(wide);

        canvas.draw(wide, null, 1);
        assertFits(wide);

        // same width, other height
        Level high = new Level(5, 7);
        canvas.draw(high, new Position(1, 1));
        assertFits(high);
    }

    @Test
    void canTakeTheKeyboard() {
        assertTrue(canvas.isFocusTraversable());
    }
}
