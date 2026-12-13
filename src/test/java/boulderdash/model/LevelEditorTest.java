package boulderdash.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LevelEditorTest {

    @Test
    void newLevelIsA25SquareField() {
        Level level = LevelEditor.createNewLevel();

        assertEquals(27, level.getWidth());
        assertEquals(27, level.getHeight());
    }

    @Test
    void placesThePickedElementAtTheCursor() {
        Level level = new Level(3, 2);
        LevelEditor editor = new LevelEditor(level);
        editor.setPickedType(ElementType.DIAMOND);

        editor.place();
        editor.moveCursor(Direction.RIGHT);
        editor.moveCursor(Direction.DOWN);
        editor.place();

        assertEquals(List.of("*..", ".*."), GamePlayer.picture(level));
    }

    @Test
    void placesNothingIfNothingIsPicked() {
        Level level = new Level(1, 1);

        new LevelEditor(level).place();

        assertEquals(List.of("."), GamePlayer.picture(level));
    }

    @Test
    void continuousPlacementFollowsTheCursorUntilSwitchedOff() {
        Level level = new Level(4, 1);
        LevelEditor editor = new LevelEditor(level);
        editor.setPickedType(ElementType.BRICK_WALL);

        editor.toggleContinuous();
        editor.moveCursor(Direction.RIGHT);
        editor.toggleContinuous();
        editor.moveCursor(Direction.RIGHT);

        assertEquals(List.of("##.."), GamePlayer.picture(level));
    }

    @Test
    void secondRockfordIsRefused() {
        Level level = new Level(2, 1);
        LevelEditor editor = new LevelEditor(level);
        editor.setPickedType(ElementType.ROCKFORD);

        editor.place();
        editor.moveCursor(Direction.RIGHT);
        editor.place();

        assertEquals(List.of("R."), GamePlayer.picture(level));
    }

    @Test
    void cursorStopsAtTheEdges() {
        LevelEditor editor = new LevelEditor(new Level(3, 2));

        for (int i = 0; i < 10; i++) {
            editor.moveCursor(Direction.RIGHT);
            editor.moveCursor(Direction.DOWN);
        }
        assertEquals(new Position(3, 2), editor.getCursor());

        for (int i = 0; i < 10; i++) {
            editor.moveCursor(Direction.LEFT);
            editor.moveCursor(Direction.UP);
        }
        assertEquals(new Position(1, 1), editor.getCursor());
    }

    @Test
    void validLevelHasThreeDiamondsAndRockford() {
        assertEquals("Add at least 3 diamonds!", problem("**R."));
        assertEquals("Add Rockford on the map!", problem("***."));
        assertDoesNotThrow(() -> new LevelEditor(GamePlayer.parse("***R")).validate());
    }

    private static String problem(String level) {
        LevelEditor editor = new LevelEditor(GamePlayer.parse(level));
        return assertThrows(InvalidLevelException.class, editor::validate).getMessage();
    }
}
