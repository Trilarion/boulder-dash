package boulderdash.client.viewmodel;

import boulderdash.model.Level;
import boulderdash.storage.LevelLoadException;
import boulderdash.storage.LevelStore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MenuViewModelTest {

    @TempDir
    Path userDir;

    private final FakeServices services = new FakeServices();
    private LevelStore store;
    private MenuViewModel menu;

    @BeforeEach
    void createMenu() {
        store = new LevelStore(userDir);
        menu = new MenuViewModel(store, services, services, services);
        menu.activate();
    }

    @Test
    void listsTheLevelsSelectsTheFirstAndPlaysMusic() {
        assertEquals(List.of("01", "02", "03", "04", "05"), menu.getLevels());
        assertEquals("01", menu.selectedLevelProperty().get());
        assertEquals(List.of("start music"), services.takeCalls());
    }

    @Test
    void newLevelsAppearAndTheSelectionStays() throws Exception {
        menu.selectedLevelProperty().set("03");
        store.save("06", new Level(1, 1));

        menu.activate();

        assertEquals(List.of("01", "02", "03", "04", "05", "06"), menu.getLevels());
        assertEquals("03", menu.selectedLevelProperty().get());
    }

    @Test
    void firstLevelIsSelectedIfTheSelectedOneWasDeleted() throws Exception {
        store.save("06", new Level(1, 1));
        menu.activate();
        menu.selectedLevelProperty().set("06");
        store.deleteUserLevel("06");

        menu.activate();

        assertEquals("01", menu.selectedLevelProperty().get());
    }

    @Test
    void startsTheSelectedLevel() {
        services.takeCalls();
        menu.selectedLevelProperty().set("02");

        menu.startGame();

        assertEquals(List.of("game 02"), services.takeCalls());
    }

    @Test
    void helpStartsWithTheContents() {
        services.takeCalls();

        menu.showHelp();

        assertEquals(List.of("help CONTENTS"), services.takeCalls());
    }

    @Test
    void reportsAGameThatCannotBeStarted() {
        services.takeCalls();
        services.gameProblem = new LevelLoadException("broken");

        menu.startGame();

        assertEquals(List.of("error The game could not be started"), services.takeCalls());
    }

    @Test
    void opensTheEditorAndQuits() {
        services.takeCalls();

        menu.openEditor();
        menu.quit();

        assertEquals(List.of("editor", "quit"), services.takeCalls());
    }

    @Test
    void bundledLevelsAreOfferedIfTheSavedOnesCannotBeListed() throws Exception {
        store.save("06", new Level(1, 1));
        services.takeCalls();

        try (var ignored = new UnreadableDirectory(userDir)) {
            menu.activate();
        }

        assertEquals(List.of("error Saved levels could not be listed in " + userDir, "start music"),
                services.takeCalls());
        assertEquals(List.of("01", "02", "03", "04", "05"), menu.getLevels());
    }
}
