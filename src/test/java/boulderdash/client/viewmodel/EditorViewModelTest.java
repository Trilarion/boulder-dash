package boulderdash.client.viewmodel;

import boulderdash.model.Direction;
import boulderdash.model.ElementType;
import boulderdash.model.Position;
import boulderdash.storage.LevelStore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.OptionalInt;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

class EditorViewModelTest {

    @TempDir
    Path userDir;

    private final FakeServices services = new FakeServices();
    private LevelStore store;
    private EditorViewModel editor;

    @BeforeEach
    void openEditor() {
        store = new LevelStore(userDir);
        editor = new EditorViewModel(store, services, services, services);
        assertEquals(List.of("stop music"), services.takeCalls());
    }

    /** Places three diamonds and Rockford in the first row. */
    private void makeValid() {
        editor.pick(ElementType.DIAMOND);
        for (int i = 0; i < 3; i++) {
            editor.place();
            editor.moveCursor(Direction.RIGHT);
        }
        editor.pick(ElementType.ROCKFORD);
        editor.place();
    }

    @Test
    void startsWithANewLevel() {
        assertNull(editor.selectedLevelProperty().get());
        assertEquals(25 * 25, editor.getLevel().count(ElementType.DIRT));
        assertEquals(List.of("01", "02", "03", "04", "05"), editor.getLevels());
    }

    @Test
    void everyChangeIsDrawn() {
        editor.pick(ElementType.DIAMOND);
        for (Runnable change : List.<Runnable>of(editor::place, () -> editor.moveCursor(Direction.RIGHT),
                editor::toggleContinuous, editor::newLevel, () -> editor.selectedLevelProperty().set("01"))) {
            long revision = editor.revisionProperty().get();
            change.run();
            assertNotEquals(revision, editor.revisionProperty().get());
        }
    }

    @Test
    void savesANewLevelUnderANewIdentifier() throws Exception {
        makeValid();

        editor.save();

        assertEquals(List.of("info Level 06 saved"), services.takeCalls());
        assertEquals("06", editor.selectedLevelProperty().get());
        assertEquals(List.of("01", "02", "03", "04", "05", "06"), editor.getLevels());
        assertEquals(3, store.load("06").count(ElementType.DIAMOND));

        // saving again overwrites it
        editor.save();
        assertEquals(List.of("info Level 06 saved"), services.takeCalls());
    }

    @Test
    void incompleteLevelIsNotSaved() throws Exception {
        editor.save();

        assertEquals(List.of("warning Add at least 3 diamonds!"), services.takeCalls());
        assertEquals(5, store.listLevelIds().size());
    }

    @Test
    void quotaAndTimeLimitAreSavedAndShownAgain() throws Exception {
        makeValid();
        editor.diamondQuotaProperty().set(" 2 ");
        editor.timeLimitProperty().set("90");

        editor.save();

        assertEquals(List.of("info Level 06 saved"), services.takeCalls());
        assertEquals(OptionalInt.of(2), store.load("06").getDiamondQuota());
        assertEquals(OptionalInt.of(90), store.load("06").getTimeLimit());

        editor.newLevel();
        assertEquals("", editor.diamondQuotaProperty().get());
        assertEquals("", editor.timeLimitProperty().get());

        editor.selectedLevelProperty().set("06");
        assertEquals("2", editor.diamondQuotaProperty().get());
        assertEquals("90", editor.timeLimitProperty().get());

        // emptying them removes them
        editor.diamondQuotaProperty().set("");
        editor.timeLimitProperty().set("");
        editor.save();
        assertTrue(store.load("06").getDiamondQuota().isEmpty());
        assertTrue(store.load("06").getTimeLimit().isEmpty());
    }

    @Test
    void invalidQuotaOrTimeLimitIsNotSaved() throws Exception {
        makeValid();

        editor.diamondQuotaProperty().set("4");
        editor.save();
        assertEquals(List.of("warning The level has only 3 diamonds to collect!"), services.takeCalls());

        editor.diamondQuotaProperty().set("0");
        editor.save();
        assertEquals(List.of("warning The number of diamonds needed has to be a whole number of at least 1, or empty!"),
                services.takeCalls());

        editor.diamondQuotaProperty().set("");
        editor.timeLimitProperty().set("soon");
        editor.save();
        assertEquals(List.of("warning The time limit has to be a whole number of at least 1, or empty!"),
                services.takeCalls());
        assertEquals("soon", editor.timeLimitProperty().get());
        assertEquals(5, store.listLevelIds().size());
    }

    @Test
    void pickedElementStaysPickedInAnotherLevel() {
        editor.pick(ElementType.MAGIC_WALL);
        editor.newLevel();

        editor.place();

        assertEquals(1, editor.getLevel().count(ElementType.MAGIC_WALL));
    }

    @Test
    void helpIsAboutTheEditor() {
        editor.showHelp();

        assertEquals(List.of("help EDITOR"), services.takeCalls());
    }

    @Test
    void selectingALevelOpensIt() {
        editor.selectedLevelProperty().set("02");

        assertEquals(7, editor.getLevel().count(ElementType.DIAMOND));
    }

    @Test
    void changedBundledLevelCanBeRestored() {
        editor.selectedLevelProperty().set("02");
        editor.pick(ElementType.BRICK_WALL);
        editor.place();
        editor.save();
        assertTrue(store.isUserLevel("02"));
        services.takeCalls();

        editor.delete();

        assertFalse(store.isUserLevel("02"));
        assertEquals("02", editor.selectedLevelProperty().get());
        assertEquals(List.of("info Your changes to level 02 were deleted, the original level is back."),
                services.takeCalls());

        editor.delete();
        assertEquals(List.of("info Level 02 ships with the game and can't be deleted."), services.takeCalls());
    }

    @Test
    void deletedOwnLevelIsReplacedByANewOne() {
        makeValid();
        editor.save();
        services.takeCalls();

        editor.delete();

        assertEquals(List.of("info Level deleted!"), services.takeCalls());
        assertNull(editor.selectedLevelProperty().get());
        assertEquals(0, editor.getLevel().count(ElementType.DIAMOND));
        assertEquals(List.of("01", "02", "03", "04", "05"), editor.getLevels());

        editor.delete();
        assertEquals(List.of("info Level not yet saved, no need to delete it!"), services.takeCalls());
    }

    @Test
    void levelThatCannotBeLoadedCanBeDeleted() throws Exception {
        Files.writeString(userDir.resolve("level08.xml"), "broken");
        editor.selectedLevelProperty().set("02");

        editor.selectedLevelProperty().set("08");
        assertEquals(List.of("error The level could not be opened"), services.takeCalls());
        assertEquals(7, editor.getLevel().count(ElementType.DIAMOND), "level 02 stays open");
        assertEquals("08", editor.selectedLevelProperty().get());

        editor.delete();
        assertEquals(List.of("info Level deleted!"), services.takeCalls());
        assertFalse(store.isUserLevel("08"));
    }

    @Test
    void savingWhileABrokenLevelIsSelectedSavesTheOpenedOne() throws Exception {
        Files.writeString(userDir.resolve("level08.xml"), "broken");
        editor.selectedLevelProperty().set("02");
        editor.selectedLevelProperty().set("08");
        services.takeCalls();

        editor.save();

        assertEquals(List.of("info Level 02 saved"), services.takeCalls());
        assertEquals("02", editor.selectedLevelProperty().get());
        assertEquals("broken", Files.readString(userDir.resolve("level08.xml")));
    }

    @Test
    void cursorMovesAndMarksWhereToPlace() {
        Position start = editor.getCursor();

        editor.moveCursor(Direction.RIGHT);

        Position cursor = editor.getCursor();
        assertEquals(new Position(start.x() + 1, start.y()), cursor);
        editor.pick(ElementType.DIAMOND);
        editor.place();
        assertEquals(ElementType.DIAMOND, editor.getLevel().get(cursor.x(), cursor.y()).getType());
    }

    @Test
    void menuCanBeOpened() {
        editor.showMenu();

        assertEquals(List.of("menu"), services.takeCalls());
    }

    @Test
    void levelStaysOpenIfItCannotBeSaved() throws Exception {
        // a file in place of the directory
        Path directory = Files.writeString(userDir.resolve("file"), "");
        editor = new EditorViewModel(new LevelStore(directory), services, services, services);
        services.takeCalls();
        makeValid();

        editor.save();

        assertEquals(List.of("error Level could not be saved to " + directory), services.takeCalls());
        assertNull(editor.selectedLevelProperty().get());
           assertEquals(3, editor.getLevel().count(ElementType.DIAMOND));
    }

    @Test
    void levelStaysOpenIfItCannotBeDeleted() throws Exception {
        makeValid();
        editor.save();
        services.takeCalls();
        // Windows refuses to delete a read-only file, other systems to delete from a read-only directory
        File locked = (File.separatorChar == '\\' ? userDir.resolve("level06.xml") : userDir).toFile();
        assertTrue(locked.setWritable(false));
        try {
            // the root user can still write
            assumeFalse(Files.isWritable(locked.toPath()));

            editor.delete();
        } finally {
            assertTrue(locked.setWritable(true));
        }

        assertEquals(List.of("error Level could not be deleted"), services.takeCalls());
        assertEquals("06", editor.selectedLevelProperty().get());
        assertEquals(3, editor.getLevel().count(ElementType.DIAMOND));
        assertTrue(store.isUserLevel("06"));
    }
}
