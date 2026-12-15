package boulderdash.client.viewmodel;

import boulderdash.model.Direction;
import boulderdash.model.Element;
import boulderdash.model.ElementType;
import boulderdash.model.InvalidLevelException;
import boulderdash.model.Level;
import boulderdash.model.Position;
import boulderdash.storage.LevelLoadException;
import boulderdash.storage.LevelStore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.OptionalInt;

import static org.junit.jupiter.api.Assertions.*;

class GameViewModelTest {

    private static final int MANY_TICKS = 40;

    @TempDir
    Path userDir;

    private final FakeServices services = new FakeServices();
    private LevelStore store;

    @BeforeEach
    void createStore() {
        store = new LevelStore(userDir);
    }

    /** Starts a game on a level with one row. */
    private GameViewModel start(ElementType... row) throws Exception {
        save(row);
        return new GameViewModel(store, "09", services, services, services);
    }

    private void save(ElementType... row) throws Exception {
        Level level = new Level(row.length, 1);
        for (int i = 0; i < row.length; i++) {
            level.set(new Position(i + 1, 1), new Element(row[i]));
        }
        store.save("09", level);
    }

    private static void tick(GameViewModel game) {
        for (int i = 0; i < MANY_TICKS; i++) {
            game.tick();
        }
    }

    @Test
    void musicStopsWhenAGameStarts() throws Exception {
        start(ElementType.ROCKFORD);

        assertEquals(List.of("stop music", "play NEW"), services.takeCalls());
    }

    @Test
    void collectingDiamondsAndWinningIsShownAndHeard() throws Exception {
        GameViewModel game = start(ElementType.ROCKFORD, ElementType.DIAMOND);
        assertEquals(1, game.remainingDiamondsProperty().get());
        services.takeCalls();

        game.run(Direction.RIGHT);
        tick(game);
        assertEquals(1, game.scoreProperty().get());
        assertEquals(0, game.remainingDiamondsProperty().get());
        assertEquals(List.of("play COIN"), services.takeCalls());

        // the exit can only be on the other cell
        game.run(Direction.LEFT);
        tick(game);
        assertEquals(List.of("result WON"), services.takeCalls());
    }

    @Test
    void bumpingIntoAWallIsHeard() throws Exception {
        GameViewModel game = start(ElementType.ROCKFORD);
        services.takeCalls();

        game.run(Direction.UP);

        assertEquals(List.of("play TOUCH"), services.takeCalls());
        assertEquals(Direction.UP, game.getRockfordDirection());
        game.stand();
        assertNull(game.getRockfordDirection());
    }

    @Test
    void levelIsOnlyDrawnAgainWhileTheGameRuns() throws Exception {
        GameViewModel game = start(ElementType.ROCKFORD);
        long revision = game.revisionProperty().get();

        game.tick();
        assertEquals(revision + 1, game.revisionProperty().get());

        game.togglePause();
        game.tick();
        assertEquals(revision + 1, game.revisionProperty().get());

        game.togglePause();
        game.tick();
        assertEquals(revision + 2, game.revisionProperty().get());
    }

    @Test
    void pauseIsShownUntilTheGameContinues() throws Exception {
        GameViewModel game = start(ElementType.ROCKFORD);
        assertFalse(game.pausedProperty().get());

        game.togglePause();
        assertTrue(game.pausedProperty().get());
        game.togglePause();
        assertFalse(game.pausedProperty().get());

        game.showHelp();
        assertTrue(game.pausedProperty().get());
        game.restart();
        assertFalse(game.pausedProperty().get());
    }

    @Test
    void gameThatHasEndedIsNotShownAsPaused() throws Exception {
        GameViewModel game = start(ElementType.ROCKFORD, ElementType.DIAMOND);
        game.run(Direction.RIGHT);
        tick(game);
        // the exit can only be on the other cell
        game.run(Direction.LEFT);
        tick(game);

        game.togglePause();

        assertFalse(game.pausedProperty().get());
    }

    @Test
    void helpPausesTheGameUntilThePlayerContinues() throws Exception {
        GameViewModel game = start(ElementType.ROCKFORD, ElementType.DIRT);
        services.takeCalls();
        game.run(Direction.RIGHT);

        game.showHelp();
        tick(game);
        assertEquals(List.of("help PLAYING"), services.takeCalls());
        assertEquals(0, game.getTicks());
        assertNull(game.getRockfordDirection());

        // opening it again does not continue the game
        game.showHelp();
        tick(game);
        assertEquals(0, game.getTicks());

        game.togglePause();
        tick(game);
        assertEquals(MANY_TICKS, game.getTicks());
    }

    @Test
    void restartBeginsAgain() throws Exception {
        GameViewModel game = start(ElementType.ROCKFORD, ElementType.DIAMOND);
        game.run(Direction.RIGHT);
        tick(game);
        long revision = game.revisionProperty().get();
        services.takeCalls();

        game.restart();

        assertEquals(0, game.scoreProperty().get());
        assertEquals(1, game.remainingDiamondsProperty().get());
        assertEquals(ElementType.DIAMOND, game.getLevel().get(2, 1).getType());
        assertNotEquals(revision, game.revisionProperty().get());
        assertEquals(List.of("play NEW"), services.takeCalls());
    }

    @Test
    void remainingTimeIsShownAndItsEndIsHeard() throws Exception {
        save(ElementType.ROCKFORD, ElementType.DIAMOND);
        Level level = store.load("09");
        level.setTimeLimit(OptionalInt.of(2));
        store.save("09", level);
        GameViewModel game = new GameViewModel(store, "09", services, services, services);
        services.takeCalls();
        assertEquals(2, game.remainingSecondsProperty().get());

        tick(game);
        assertEquals(1, game.remainingSecondsProperty().get());
        tick(game);
        assertEquals(0, game.remainingSecondsProperty().get());
        assertEquals(List.of("play DIE"), services.takeCalls());
        tick(game);
        assertEquals(List.of("result TIME_UP"), services.takeCalls());

        game.restart();
        assertEquals(2, game.remainingSecondsProperty().get());
    }

    @Test
    void beingHitIsShownAndHeard() throws Exception {
        Level level = new Level(1, 3);
        level.set(new Position(1, 1), new Element(ElementType.BOULDER));
        level.set(new Position(1, 2), new Element(ElementType.EMPTY));
        level.set(new Position(1, 3), new Element(ElementType.ROCKFORD));
        store.save("09", level);
        GameViewModel game = new GameViewModel(store, "09", services, services, services);
        services.takeCalls();

        tick(game);

        assertEquals(List.of("play DIE", "result ROCKFORD_HIT"), services.takeCalls());
    }

    @Test
    void noTimeIsShownWithoutALimit() throws Exception {
        assertNull(start(ElementType.ROCKFORD).remainingSecondsProperty().get());
    }

    @Test
    void currentGameGoesOnIfItCannotBeRestarted() throws Exception {
        GameViewModel game = start(ElementType.ROCKFORD, ElementType.DIAMOND);
        Level level = game.getLevel();
        services.takeCalls();
        Files.delete(userDir.resolve("level09.xml"));

        game.restart();

        assertSame(level, game.getLevel());
        assertEquals(List.of("error The level could not be restarted"), services.takeCalls());
    }

    @Test
    void missingAndUnplayableLevelsAreRefused() throws Exception {
        assertThrows(LevelLoadException.class, () -> new GameViewModel(store, "77", services, services, services));
        assertThrows(InvalidLevelException.class, () -> start(ElementType.DIAMOND));
        assertTrue(services.takeCalls().isEmpty(), "the music of the menu goes on");
    }

    @Test
    void menuCanBeOpened() throws Exception {
        GameViewModel game = start(ElementType.ROCKFORD);
        services.takeCalls();

        game.showMenu();

        assertEquals(List.of("menu"), services.takeCalls());
    }
}
