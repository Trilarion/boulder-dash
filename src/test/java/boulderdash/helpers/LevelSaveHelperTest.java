package boulderdash.helpers;

import java.io.IOException;
import boulderdash.models.BoulderModel;
import boulderdash.models.DiamondModel;
import boulderdash.models.DisplayableElementModel;
import boulderdash.models.DirtModel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LevelSaveHelperTest {

    @TempDir
    Path userDir;

    /** A field with the same outer shape as the editor produces: 27x27 including the border. */
    private static DisplayableElementModel[][] emptyField() {
        return new DisplayableElementModel[27][27];
    }

    @Test
    void missingLevelIdWritesNothing() throws Exception {
        LevelStore store = new LevelStore(userDir);

        LevelSaveHelper save = new LevelSaveHelper(store, null, emptyField());

        assertFalse(save.isSaved());
        assertFalse(Files.exists(store.getUserLevelPath("01")));
        assertEquals(List.of("01", "02", "03", "04", "05"), store.listLevelIds(), "only bundled levels exist");
    }

    @Test
    void elementsKeepTheirCoordinatesAfterSaveAndLoad() throws Exception {
        LevelStore store = new LevelStore(userDir);
        DisplayableElementModel[][] grid = emptyField();
        grid[5][7] = new DiamondModel();
        grid[12][3] = new BoulderModel(false);

        assertTrue(new LevelSaveHelper(store, "09", grid).isSaved());

        LevelLoadHelper loaded = new LevelLoadHelper(store, "09");
        assertEquals("diamond", loaded.getGroundGrid()[5][7].getSpriteName());
        assertEquals("boulder", loaded.getGroundGrid()[12][3].getSpriteName());
        assertEquals(1, loaded.getDiamondsToCatch());
    }

    @Test
    void emptyCellsAreStoredAsDirt() throws Exception {
        LevelStore store = new LevelStore(userDir);

        assertTrue(new LevelSaveHelper(store, "08", emptyField()).isSaved());

        LevelLoadHelper loaded = new LevelLoadHelper(store, "08");
        assertInstanceOf(DirtModel.class, loaded.getGroundGrid()[4][4]);
    }

    @Test
    void convertibleFlagSurvivesSaveAndLoad() throws Exception {
        LevelStore store = new LevelStore(userDir);
        DisplayableElementModel[][] grid = emptyField();
        grid[6][6] = new BoulderModel(true);

        assertTrue(new LevelSaveHelper(store, "07", grid).isSaved());

        assertTrue(new LevelLoadHelper(store, "07").getGroundGrid()[6][6].isConvertible());
    }

    @Test
    void failedSaveKeepsThePreviousLevel() throws Exception {
        LevelStore store = new LevelStore(userDir);
        Path level = store.getUserLevelPath("09");
        Files.writeString(level, "previous content");
        // a non-empty directory in place of the temporary file makes writing fail
        Files.createDirectories(userDir.resolve("level09.xml.tmp/blocker"));

        assertThrows(IOException.class, () -> new LevelSaveHelper(store, "09", emptyField()));

        assertEquals("previous content", Files.readString(level));
    }
}
