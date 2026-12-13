package boulderdash.client.viewmodel;

import boulderdash.model.Direction;
import boulderdash.model.ElementType;
import boulderdash.storage.LevelStore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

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
    void pickedElementStaysPickedInAnotherLevel() {
        editor.pick(ElementType.MAGIC_WALL);
        editor.newLevel();

        editor.place();

        assertEquals(1, editor.getLevel().count(ElementType.MAGIC_WALL));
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
}
