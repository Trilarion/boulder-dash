package boulderdash.model;

import org.junit.jupiter.api.Test;

import java.util.OptionalInt;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class LevelTest {

    @Test
    void newLevelIsDirtSurroundedBySteel() {
        Level level = new Level(3, 2);

        assertEquals(5, level.getWidth());
        assertEquals(4, level.getHeight());
        for (int x = 0; x < 5; x++) {
            for (int y = 0; y < 4; y++) {
                boolean edge = x == 0 || y == 0 || x == 4 || y == 3;
                assertEquals(edge ? ElementType.STEEL_WALL : ElementType.DIRT, level.get(x, y).getType());
            }
        }
    }

    @Test
    void surroundingSteelWallCannotBeChanged() {
        Level level = new Level(3, 2);

        for (Position edge : new Position[]{new Position(0, 1), new Position(1, 0), new Position(4, 1), new Position(1, 3)}) {
            assertFalse(level.isInside(edge));
            assertThrows(IllegalArgumentException.class, () -> level.set(edge, new Element(ElementType.DIRT)));
        }
        assertTrue(level.isInside(new Position(3, 2)));
    }

    @Test
    void sizeHasToBePositive() {
        assertThrows(IllegalArgumentException.class, () -> new Level(0, 5));
        assertThrows(IllegalArgumentException.class, () -> new Level(5, -1));
    }

    @Test
    void countsElementsAndFindsRockford() {
        Level level = GamePlayer.parse("*..", "*R*");

        assertEquals(3, level.count(ElementType.DIAMOND));
        assertEquals(Optional.of(new Position(2, 2)), level.findRockford());
        assertTrue(new Level(2, 2).findRockford().isEmpty());
    }

    @Test
    void quotaAndTimeLimitAreOptionalButPositive() {
        Level level = new Level(1, 1);
        assertTrue(level.getDiamondQuota().isEmpty());
        assertTrue(level.getTimeLimit().isEmpty());

        assertThrows(IllegalArgumentException.class, () -> level.setDiamondQuota(OptionalInt.of(0)));
        assertThrows(IllegalArgumentException.class, () -> level.setTimeLimit(OptionalInt.of(-1)));
    }
}
