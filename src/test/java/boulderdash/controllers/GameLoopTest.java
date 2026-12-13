package boulderdash.controllers;

import boulderdash.Options;
import boulderdash.helpers.LevelStore;
import boulderdash.models.BoulderModel;
import boulderdash.models.ElementType;
import boulderdash.models.LevelModel;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The game loop is driven by calling {@link GameLoop#tick()} directly, its timer is never started.
 */
class GameLoopTest {

    private static final int WIDTH = 4;
    private static final int HEIGHT = 3;
    // positions on the grid, which has a border around the level
    private static final int BOULDER_X = 3;
    private static final int BOULDER_Y = 1;

    @TempDir
    Path userDir;

    private String previousDirectory;
    private LevelModel level;
    private RockfordUpdateController rockfordController;
    private final List<Boolean> results = new ArrayList<>();
    private GameLoop loop;

    @BeforeEach
    void startGame() throws Exception {
        previousDirectory = System.setProperty(LevelStore.DIRECTORY_PROPERTY, userDir.toString());

        // Rockford top left, otherwise empty
        StringBuilder xml = new StringBuilder("<bd-level><size><width>" + WIDTH + "</width><height>" + HEIGHT
                + "</height></size><grid state=\"initial\">");
        for (int y = 0; y < HEIGHT; y++) {
            xml.append("<line index=\"").append(y).append("\">");
            for (int x = 0; x < WIDTH; x++) {
                String name = y == 0 && x == 0 ? "rockford" : "black";
                xml.append("<item index=\"").append(x).append("\"><sprite name=\"").append(name).append("\"/></item>");
            }
            xml.append("</line>");
        }
        Files.writeString(userDir.resolve("level52.xml"), xml.append("</grid></bd-level>"));

        level = new LevelModel("52", null);
        level.getRockford().setCollisionDone(true); // no sound, so that no audio is needed
        level.getGroundLevelModel()[BOULDER_X][BOULDER_Y] = new BoulderModel(false);

        rockfordController = new RockfordUpdateController(level);
        loop = new GameLoop(level, rockfordController, new BoulderAndDiamondController(level, null), results::add);
    }

    @AfterEach
    void restoreDirectory() {
        if (previousDirectory == null) {
            System.clearProperty(LevelStore.DIRECTORY_PROPERTY);
        } else {
            System.setProperty(LevelStore.DIRECTORY_PROPERTY, previousDirectory);
        }
    }

    private void tick(int times) {
        for (int i = 0; i < times; i++) {
            loop.tick();
        }
    }

    private ElementType typeAt(int x, int y) {
        return level.getDisplayableElement(x, y).getType();
    }

    @Test
    void missedTicksAreDroppedAfterALongDelay() {
        long tick = Options.TICK_MILLIS * 1_000_000L;

        assertEquals(0, GameLoop.dueTicks(tick, tick - 1));
        assertEquals(1, GameLoop.dueTicks(tick, tick));
        assertEquals(2, GameLoop.dueTicks(tick, 2 * tick));
        assertEquals(3, GameLoop.dueTicks(tick, 1000 * tick));
    }

    @Test
    void boulderFallsOnPhysicsTicksOnly() {
        tick(Options.PHYSICS_TICKS - 1);
        assertEquals(ElementType.BOULDER, typeAt(BOULDER_X, BOULDER_Y));

        tick(1);
        assertEquals(ElementType.EMPTY, typeAt(BOULDER_X, BOULDER_Y));
        assertEquals(ElementType.BOULDER, typeAt(BOULDER_X, BOULDER_Y + 1));
    }

    @Test
    void rockfordMovesOnMoveTicksOnly() {
        rockfordController.moveRockford(2, 1);

        tick(Options.ROCKFORD_TICKS - 1);
        assertEquals(1, level.getRockfordPositionX());

        tick(1);
        assertEquals(2, level.getRockfordPositionX());
        assertEquals(1, level.getRockfordPositionY());
    }

    @Test
    void nothingChangesWhilePaused() {
        level.setGamePaused(true);
        rockfordController.moveRockford(2, 1);

        tick(2 * Options.PHYSICS_TICKS);

        assertEquals(ElementType.BOULDER, typeAt(BOULDER_X, BOULDER_Y));
        assertEquals(1, level.getRockfordPositionX());

        level.setGamePaused(false);
        tick(Options.ROCKFORD_TICKS);
        assertEquals(2, level.getRockfordPositionX());
    }

    @Test
    void wonGameIsReportedOnceAfterADelay() {
        level.setGameRunning(false);

        tick(Options.END_TICKS - 1);
        assertTrue(results.isEmpty());

        tick(1);
        assertEquals(List.of(true), results);

        tick(Options.END_TICKS);
        assertEquals(List.of(true), results);
    }

    @Test
    void lostGameIsReportedAsLost() {
        level.getRockford().setHasExploded(true);
        level.setGameRunning(false);

        tick(Options.END_TICKS);

        assertEquals(List.of(false), results);
    }

    @Test
    void endedGameChangesNoMore() {
        level.setGameRunning(false);
        rockfordController.moveRockford(2, 1);

        tick(2 * Options.PHYSICS_TICKS);

        assertEquals(ElementType.BOULDER, typeAt(BOULDER_X, BOULDER_Y));
        assertEquals(1, level.getRockfordPositionX());
    }
}
