package boulderdash.client.view;

import boulderdash.model.Direction;
import boulderdash.model.ElementType;
import javafx.scene.image.Image;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class SpritesTest {

    private final Sprites sprites = new Sprites();

    @ParameterizedTest
    @EnumSource(ElementType.class)
    void everyElementHasAnImageOfTheSizeOfACell(ElementType type) {
        Image image = sprites.get(type, null, 0);

        assertEquals(Sprites.SIZE, image.getWidth());
        assertEquals(Sprites.SIZE, image.getHeight());
    }

    @ParameterizedTest
    @CsvSource({"DIAMOND, 8", "MAGIC_WALL, 4", "ROCKFORD, 8", "BOULDER, 1"})
    void animationShowsAllFramesAndRepeats(ElementType type, int frames) {
        Set<Image> shown = new HashSet<>();
        for (int i = 0; i < frames; i++) {
            shown.add(sprites.get(type, null, (long) i * Sprites.FRAME_TICKS));
        }

        assertEquals(frames, shown.size());
        assertSame(sprites.get(type, null, 0), sprites.get(type, null, (long) frames * Sprites.FRAME_TICKS));
    }

    @Test
    void frameChangesEveryFourTicks() {
        Image first = sprites.get(ElementType.DIAMOND, null, 0);

        assertSame(first, sprites.get(ElementType.DIAMOND, null, Sprites.FRAME_TICKS - 1));
        assertNotSame(first, sprites.get(ElementType.DIAMOND, null, Sprites.FRAME_TICKS));
    }

    @Test
    void rockfordLooksDifferentStandingAndRunning() {
        Image standing = sprites.get(ElementType.ROCKFORD, null, 0);
        Image left = sprites.get(ElementType.ROCKFORD, Direction.LEFT, 0);
        Image right = sprites.get(ElementType.ROCKFORD, Direction.RIGHT, 0);
        Image up = sprites.get(ElementType.ROCKFORD, Direction.UP, 0);

        assertEquals(4, Set.of(standing, left, right, up).size());
        assertSame(up, sprites.get(ElementType.ROCKFORD, Direction.DOWN, 12345));
    }

    @Test
    void cursorIsAFrameThatShowsTheElementBelow() {
        Image cursor = sprites.cursor();

        assertEquals(0, cursor.getPixelReader().getArgb(Sprites.SIZE / 2, Sprites.SIZE / 2));
        assertNotEquals(0, cursor.getPixelReader().getArgb(0, 0));
    }
}
