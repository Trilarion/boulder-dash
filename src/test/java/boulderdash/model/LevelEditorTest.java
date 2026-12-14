package boulderdash.model;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.OptionalInt;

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

    @Test
    void quotaCannotBeHigherThanTheDiamondsThatCanBeCollected() {
        assertEquals("The level has only 3 diamonds to collect!", problem(withQuota(4, "***R")));
        assertDoesNotThrow(() -> new LevelEditor(withQuota(3, "***R")).validate());

        // only a magic wall turns convertible boulders into diamonds
        assertEquals("The level has only 3 diamonds to collect!", problem(withQuota(4, "***Rco")));
        assertEquals("The level has only 4 diamonds to collect!", problem(withQuota(5, "***RcoM")));
        assertDoesNotThrow(() -> new LevelEditor(withQuota(4, "***RcoM")).validate());
    }

    private static Level withQuota(int quota, String row) {
        Level level = GamePlayer.parse(row);
        level.setDiamondQuota(OptionalInt.of(quota));
        return level;
    }

    private static String problem(String level) {
        return problem(GamePlayer.parse(level));
    }

    private static String problem(Level level) {
        LevelEditor editor = new LevelEditor(level);
        return assertThrows(InvalidLevelException.class, editor::validate).getMessage();
    }
}
