package boulderdash.helpers;

import boulderdash.exceptions.LevelLoadException;
import boulderdash.models.BoulderModel;
import boulderdash.models.DiamondModel;
import boulderdash.models.DisplayableElementModel;
import boulderdash.models.RockfordModel;
import boulderdash.models.SteelWallModel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Loads small hand-written level files from a temporary user directory, so every
 * case is explicit and independent of the bundled levels.
 */
class LevelLoadHelperFromStoreTest {

    @TempDir
    Path userDir;

    private LevelStore store() {
        return new LevelStore(userDir);
    }

    /** Writes a level file with the given size and grid lines, and returns the level id. */
    private String writeLevel(String id, int width, int height, String... gridLines) throws IOException {
        StringBuilder xml = new StringBuilder("""
                <?xml version="1.0"?>
                <bd-level><name>Test</name><size><width>%d</width><height>%d</height></size>
                """.formatted(width, height));
        if (gridLines.length > 0) {
            xml.append("<grid state=\"initial\">");
            for (String line : gridLines) {
                xml.append(line);
            }
            xml.append("</grid>");
        }
        xml.append("</bd-level>");
        Files.writeString(store().getUserLevelPath(id), xml.toString());
        return id;
    }

    /** One grid line: a list of sprite names by column, null meaning an empty item. */
    private static String line(int index, String... sprites) {
        StringBuilder sb = new StringBuilder("<line index=\"" + index + "\">");
        for (int i = 0; i < sprites.length; i++) {
            sb.append("<item index=\"").append(i).append("\">");
            if (sprites[i] != null) {
                sb.append("<sprite group=\"field\" name=\"").append(sprites[i])
                        .append("\" state=\"initial\"/>");
            }
            sb.append("</item>");
        }
        return sb.append("</line>").toString();
    }

    @Test
    void missingLevelFileIsReported() throws Exception {
        assertThrows(LevelLoadException.class, () -> new LevelLoadHelper(store(), "77"));
    }

    @Test
    void truncatedXmlIsReported() throws Exception {
        Files.writeString(store().getUserLevelPath("70"), "<bd-level><name>x</name>");

        assertThrows(LevelLoadException.class, () -> new LevelLoadHelper(store(), "70"));
    }

    @Test
    void gridOutsideTheDeclaredSizeIsReported() throws Exception {
        String id = writeLevel("71", 2, 1, line(5, "dirt"));

        assertThrows(LevelLoadException.class, () -> new LevelLoadHelper(store(), id));
    }

    @Test
    void invalidSizeIsReported() throws Exception {
        String id = writeLevel("72", -5, 1);

        assertThrows(LevelLoadException.class, () -> new LevelLoadHelper(store(), id));
    }

    @Test
    void nullLevelIdLoadsNothing() throws Exception {
        LevelLoadHelper level = new LevelLoadHelper(store(), null);

        assertNull(level.getLevelId());
        assertNull(level.getGroundGrid());
    }

    @Test
    void levelWithoutGridHasEmptyCells() throws Exception {
        String id = writeLevel("10", 2, 2);

        DisplayableElementModel[][] grid = new LevelLoadHelper(store(), id).getGroundGrid();

        assertEquals(4, grid.length);
        assertEquals(4, grid[0].length);
        assertNull(grid[1][1]);
        assertEquals(0, new LevelLoadHelper(store(), id).getDiamondsToCatch());
    }

    @Test
    void spritesAreMappedToColumnAndRowWithBorderOffset() throws Exception {
        // Item index is the column, line index is the row. The loader shifts both by the border.
        String id = writeLevel("11", 3, 2,
                line(0, "steelwall", null, null),
                line(1, null, null, "diamond"));

        DisplayableElementModel[][] grid = new LevelLoadHelper(store(), id).getGroundGrid();

        assertInstanceOf(SteelWallModel.class, grid[1][1]);
        assertInstanceOf(DiamondModel.class, grid[3][2]);
        assertNull(grid[2][1]);
    }

    @Test
    void diamondsAreCounted() throws Exception {
        String id = writeLevel("12", 3, 1,
                line(0, "diamond", "diamond", "boulder"));

        assertEquals(2, new LevelLoadHelper(store(), id).getDiamondsToCatch());
    }

    @Test
    void rockfordPositionAndInstanceAreRecorded() throws Exception {
        String id = writeLevel("13", 3, 2,
                line(0, null, "rockford", null),
                line(1, null, null, null));

        LevelLoadHelper level = new LevelLoadHelper(store(), id);

        assertEquals(2, level.getRockfordPositionX());
        assertEquals(1, level.getRockfordPositionY());
        RockfordModel rockford = level.getRockfordInstance();
        assertNotNull(rockford);
        assertSame(rockford, level.getGroundGrid()[2][1]);
    }

    @Test
    void levelWithoutRockfordHasNoRockfordInstance() throws Exception {
        String id = writeLevel("14", 2, 1, line(0, "diamond", null));

        assertNull(new LevelLoadHelper(store(), id).getRockfordInstance());
    }

    @Test
    void convertibleAttributeIsReadForBoulders() throws Exception {
        String id = writeLevel("15", 2, 1,
                "<line index=\"0\"><item index=\"0\"><sprite group=\"field\" name=\"boulder\" "
                        + "state=\"initial\" convertible=\"1\"/></item>"
                        + "<item index=\"1\"><sprite group=\"field\" name=\"boulder\" state=\"initial\"/></item></line>");

        DisplayableElementModel[][] grid = new LevelLoadHelper(store(), id).getGroundGrid();

        assertInstanceOf(BoulderModel.class, grid[1][1]);
        assertTrue(grid[1][1].isConvertible());
        assertFalse(grid[2][1].isConvertible());
    }

    @Test
    void unknownSpriteNameIsReported() throws Exception {
        String id = writeLevel("16", 2, 1, line(0, "unicorn", "diamond"));

        LevelLoadException error = assertThrows(LevelLoadException.class, () -> new LevelLoadHelper(store(), id));

        assertTrue(error.getMessage().contains("unicorn"));
    }

    @Test
    void spriteWithoutNameLeavesCellEmpty() throws Exception {
        String id = writeLevel("17", 1, 1,
                "<line index=\"0\"><item index=\"0\"><sprite group=\"field\" name=\"\" state=\"initial\"/></item></line>");

        assertNull(new LevelLoadHelper(store(), id).getGroundGrid()[1][1]);
    }
}
