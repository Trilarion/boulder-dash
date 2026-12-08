package boulderdash.helpers;

import boulderdash.models.DisplayableElementModel;
import boulderdash.models.RockfordModel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class LevelLoadHelperTest {

    @ParameterizedTest
    @CsvSource({"01, 3", "02, 7", "03, 8", "04, 10", "05, 18"})
    void countsDiamondsInBundledLevels(String levelId, int expectedDiamonds) throws Exception {
        LevelLoadHelper level = new LevelLoadHelper(levelId);

        assertEquals(expectedDiamonds, level.getDiamondsToCatch());
    }

    @Test
    void sizeIncludesBorder() throws Exception {
        LevelLoadHelper level = new LevelLoadHelper("01");

        // level01.xml declares 25x25, the loader adds a one-cell border on each side
        assertEquals(27, level.getWidthSizeValue());
        assertEquals(27, level.getHeightSizeValue());
        DisplayableElementModel[][] grid = level.getGroundGrid();
        assertEquals(27, grid.length);
        assertEquals(27, grid[0].length);
    }

    @Test
    void locatesRockfordInTheGrid() throws Exception {
        LevelLoadHelper level = new LevelLoadHelper("01");

        RockfordModel rockford = level.getRockfordInstance();
        assertNotNull(rockford);
        assertSame(rockford, level.getGroundGrid()[level.getRockfordPositionX()][level.getRockfordPositionY()]);
    }

    @Test
    void bundledLevelsHaveNameButNoDates() throws Exception {
        LevelLoadHelper level = new LevelLoadHelper("01");

        assertEquals("01", level.getLevelId());
        assertEquals("Unknown Level Name", level.getNameValue());
        assertTrue(level.getDateCreatedValue().isEmpty());
        assertTrue(level.getDateModifiedValue().isEmpty());
    }

    @Test
    void readsIsoDates() throws Exception {
        // test resource: src/test/resources/levels/level90.xml
        LevelLoadHelper level = new LevelLoadHelper("90");

        assertEquals("Dated Test Level", level.getNameValue());
        assertEquals(Optional.of(Instant.parse("2024-03-01T12:00:00Z")), level.getDateCreatedValue());
        assertEquals(Optional.of(Instant.parse("2025-06-15T08:30:00Z")), level.getDateModifiedValue());
        assertEquals(3, level.getWidthSizeValue());
    }

    @Test
    void readsLegacyDatesAndTreatsPlaceholderAsUnknown() throws Exception {
        // test resource: src/test/resources/levels/level91.xml
        LevelLoadHelper level = new LevelLoadHelper("91");

        assertEquals(Optional.of(Instant.parse("2019-01-02T03:04:05Z")), level.getDateCreatedValue());
        assertTrue(level.getDateModifiedValue().isEmpty());
    }
}
