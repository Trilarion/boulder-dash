package boulderdash.storage;

import boulderdash.model.Element;
import boulderdash.model.ElementType;
import boulderdash.model.Level;
import boulderdash.model.Position;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;

import static org.junit.jupiter.api.Assertions.*;

class LevelStoreTest {

    @TempDir
    Path userDir;

    private LevelStore store;

    @BeforeEach
    void createStore() {
        store = new LevelStore(userDir);
    }

    /** Writes a level file with the given content of the root element. */
    private void write(String levelId, String content) throws IOException {
        Files.writeString(store.getUserLevelPath(levelId), "<bd-level>" + content + "</bd-level>");
    }

    private static String size(int width, int height) {
        return "<size><width>" + width + "</width><height>" + height + "</height></size>";
    }

    private static String grid(int line, int item, String spriteAttributes) {
        return "<grid state=\"initial\"><line index=\"" + line + "\"><item index=\"" + item + "\"><sprite "
                + spriteAttributes + "/></item></line></grid>";
    }

    // listing and deleting

    @Test
    void listsBundledLevelsWhenUserDirectoryIsMissing() throws Exception {
        store = new LevelStore(userDir.resolve("does-not-exist"));

        assertEquals(List.of("01", "02", "03", "04", "05"), store.listLevelIds());
        assertEquals("06", store.nextFreeLevelId());
    }

    @Test
    void listsUserLevelsSortedNumerically() throws Exception {
        write("12", "");
        write("07", "");
        Files.writeString(userDir.resolve("notes.txt"), "ignored");
        Files.writeString(userDir.resolve("level-copy.xml"), "ignored");
        Files.createDirectory(userDir.resolve("level20.xml"));

        assertEquals(List.of("01", "02", "03", "04", "05", "07", "12"), store.listLevelIds());
        assertEquals("13", store.nextFreeLevelId());
    }

    @Test
    void rejectsIdentifiersThatAreNotNumbers() {
        assertThrows(IllegalArgumentException.class, () -> store.load("../evil"));
        assertThrows(IllegalArgumentException.class, () -> store.save("level01", new Level(1, 1)));
    }

    @Test
    void deletingRemovesOnlyTheUserCopy() throws Exception {
        write("01", size(1, 1));
        assertEquals(3, store.load("01").getWidth(), "the user level takes precedence");

        assertTrue(store.deleteUserLevel("01"));

        assertFalse(store.isUserLevel("01"));
        assertTrue(store.isBundled("01"));
        assertEquals(27, store.load("01").getWidth());
        assertFalse(store.deleteUserLevel("01"), "nothing left to delete");
    }

    // loading

    @ParameterizedTest
    @CsvSource({"01, 3", "02, 7", "03, 8", "04, 10", "05, 18"})
    void loadsBundledLevels(String levelId, int diamonds) throws Exception {
        Level level = store.load(levelId);

        assertEquals(27, level.getWidth());
        assertEquals(27, level.getHeight());
        assertEquals(diamonds, level.count(ElementType.DIAMOND));
        assertTrue(level.findRockford().isPresent());
        assertEquals(Level.DEFAULT_NAME, level.getName());
        assertTrue(level.getCreated().isEmpty());
        assertTrue(level.getDiamondQuota().isEmpty());
        assertTrue(level.getTimeLimit().isEmpty());
    }

    @Test
    void readsNameAndDates() throws Exception {
        // test resources: src/test/resources/levels
        assertEquals("Dated Test Level", store.load("90").getName());
        assertEquals(Optional.of(Instant.parse("2024-03-01T12:00:00Z")), store.load("90").getCreated());
        assertEquals(Optional.of(Instant.parse("2019-01-02T03:04:05Z")), store.load("91").getCreated());
    }

    @Test
    void itemIsTheColumnAndLineIsTheRow() throws Exception {
        write("11", size(3, 2) + grid(1, 2, "name=\"diamond\""));

        Level level = store.load("11");

        assertEquals(ElementType.DIAMOND, level.get(3, 2).getType());
        assertEquals(5, level.count(ElementType.DIRT), "missing cells are dirt");
    }

    @Test
    void readsConvertibleBoulders() throws Exception {
        write("15", size(1, 1) + grid(0, 0, "name=\"boulder\" convertible=\"1\""));
        write("16", size(1, 1) + grid(0, 0, "name=\"boulder\""));

        assertTrue(store.load("15").get(1, 1).isConvertible());
        assertFalse(store.load("16").get(1, 1).isConvertible());
    }

    @Test
    void elementWithoutNameIsDirt() throws Exception {
        write("17", size(1, 1) + grid(0, 0, "name=\"\""));

        assertEquals(ElementType.DIRT, store.load("17").get(1, 1).getType());
    }

    @Test
    void missingLevelIsReported() {
        LevelLoadException error = assertThrows(LevelLoadException.class, () -> store.load("77"));

        assertTrue(error.getMessage().contains("77"));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "<name>",
            "<size><width>-5</width><height>1</height></size>",
            "<size><width>x</width><height>1</height></size>",
            "",
    })
    void invalidFileIsReported(String content) throws Exception {
        write("70", content);

        assertThrows(LevelLoadException.class, () -> store.load("70"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"<diamonds>0</diamonds>", "<diamonds>many</diamonds>", "<diamonds/>",
            "<time>-1</time>", "<time>1.5</time>"})
    void invalidRulesAreReported(String rules) throws Exception {
        write("70", size(1, 1) + "<rules>" + rules + "</rules>");

        assertThrows(LevelLoadException.class, () -> store.load("70"));
    }

    @Test
    void elementOutsideTheLevelIsReported() throws Exception {
        write("71", size(2, 1) + grid(5, 0, "name=\"dirt\""));
        assertThrows(LevelLoadException.class, () -> store.load("71"));

        // on the steel wall around the level
        write("71", size(2, 1) + grid(0, 2, "name=\"dirt\""));
        assertThrows(LevelLoadException.class, () -> store.load("71"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"unicorn", "door", "cursor"})
    void elementThatCannotBeInAFileIsReported(String name) throws Exception {
        write("16", size(1, 1) + grid(0, 0, "name=\"" + name + "\""));

        LevelLoadException error = assertThrows(LevelLoadException.class, () -> store.load("16"));

        assertTrue(error.getMessage().contains(name));
        assertTrue(error.getMessage().contains("16"));
    }

    // saving

    @Test
    void savedLevelIsTheSameWhenLoadedBack() throws Exception {
        store = new LevelStore(userDir.resolve("created/on/save"));
        Level level = store.load("03");
        level.set(new Position(5, 7), new Element(ElementType.BOULDER, true));

        store.save("09", level);

        Level loaded = store.load("09");
        assertEquals(level.getWidth(), loaded.getWidth());
        assertEquals(level.getHeight(), loaded.getHeight());
        for (int x = 0; x < level.getWidth(); x++) {
            for (int y = 0; y < level.getHeight(); y++) {
                assertEquals(level.get(x, y).getType(), loaded.get(x, y).getType());
                assertEquals(level.get(x, y).isConvertible(), loaded.get(x, y).isConvertible());
            }
        }
        assertTrue(loaded.getCreated().isPresent());
    }

    @Test
    void savingKeepsNameAndCreationDate() throws Exception {
        store.save("09", store.load("90"));

        assertEquals("Dated Test Level", store.load("09").getName());
        assertEquals(Optional.of(Instant.parse("2024-03-01T12:00:00Z")), store.load("09").getCreated());
    }

    @ParameterizedTest
    @CsvSource({"2, 90", "2,", ", 90", ","})
    void savingKeepsTheRules(Integer quota, Integer seconds) throws Exception {
        OptionalInt expectedQuota = quota == null ? OptionalInt.empty() : OptionalInt.of(quota);
        OptionalInt expectedLimit = seconds == null ? OptionalInt.empty() : OptionalInt.of(seconds);
        Level level = new Level(2, 2);
        level.setDiamondQuota(expectedQuota);
        level.setTimeLimit(expectedLimit);

        store.save("09", level);

        assertEquals(expectedQuota, store.load("09").getDiamondQuota());
        assertEquals(expectedLimit, store.load("09").getTimeLimit());
        assertEquals(quota != null || seconds != null,
                Files.readString(store.getUserLevelPath("09")).contains("<rules>"));
    }

    @Test
    void failedSaveKeepsThePreviousLevel() throws Exception {
        write("09", "previous content");
        String previous = Files.readString(store.getUserLevelPath("09"));
        // a non-empty directory in place of the temporary file makes writing fail
        Files.createDirectories(userDir.resolve("level09.xml.tmp/blocker"));

        assertThrows(IOException.class, () -> store.save("09", new Level(2, 2)));

        assertEquals(previous, Files.readString(store.getUserLevelPath("09")));
    }

    // default directory

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", " ", "some/folder"})
    void defaultDirectoryCanBeOverridden(String configured) {
        Path inHome = Path.of(System.getProperty("user.home"), ".boulderdash", "levels");
        Path expected = configured == null || configured.isBlank() ? inHome : Path.of(configured);
        String previous = System.getProperty(LevelStore.DIRECTORY_PROPERTY);
        try {
            setDirectoryProperty(configured);

            // only creates the store, does not access the directory
            assertEquals(expected, LevelStore.getDefault().userLevelDirectory());
        } finally {
            setDirectoryProperty(previous);
        }
    }

    private static void setDirectoryProperty(String value) {
        if (value == null) {
            System.clearProperty(LevelStore.DIRECTORY_PROPERTY);
        } else {
            System.setProperty(LevelStore.DIRECTORY_PROPERTY, value);
        }
    }
}
