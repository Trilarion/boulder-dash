package boulderdash.controllers;

import boulderdash.helpers.LevelStore;
import boulderdash.models.BoulderModel;
import boulderdash.models.DisplayableElementModel;
import boulderdash.models.ElementType;
import boulderdash.models.ExpandingWallModel;
import boulderdash.models.LevelModel;
import boulderdash.models.SteelWallModel;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Every element acts at most once per round of {@link BoulderAndDiamondController#step()}.
 * Positions are on the grid, which has a border around the level, so the empty level spans 1..7 × 1..4.
 */
class BoulderAndDiamondControllerTest {

    private static final int WIDTH = 7;
    private static final int HEIGHT = 4;

    @TempDir
    Path userDir;

    private String previousDirectory;
    private LevelModel level;
    private BoulderAndDiamondController controller;

    @BeforeEach
    void loadEmptyLevel() throws Exception {
        previousDirectory = System.setProperty(LevelStore.DIRECTORY_PROPERTY, userDir.toString());

        // Rockford bottom left, otherwise empty
        StringBuilder xml = new StringBuilder("<bd-level><size><width>" + WIDTH + "</width><height>" + HEIGHT
                + "</height></size><grid state=\"initial\">");
        for (int y = 0; y < HEIGHT; y++) {
            xml.append("<line index=\"").append(y).append("\">");
            for (int x = 0; x < WIDTH; x++) {
                String name = y == HEIGHT - 1 && x == 0 ? "rockford" : "black";
                xml.append("<item index=\"").append(x).append("\"><sprite name=\"").append(name).append("\"/></item>");
            }
            xml.append("</line>");
        }
        Files.writeString(userDir.resolve("level53.xml"), xml.append("</grid></bd-level>"));

        level = new LevelModel("53", null);
        controller = new BoulderAndDiamondController(level, null);
    }

    @AfterEach
    void restoreDirectory() {
        if (previousDirectory == null) {
            System.clearProperty(LevelStore.DIRECTORY_PROPERTY);
        } else {
            System.setProperty(LevelStore.DIRECTORY_PROPERTY, previousDirectory);
        }
    }

    private void put(int x, int y, DisplayableElementModel element) {
        level.getGroundLevelModel()[x][y] = element;
    }

    private ElementType typeAt(int x, int y) {
        return level.getDisplayableElement(x, y).getType();
    }

    @Test
    void wallGrowsOneCellEachWayPerRound() {
        put(4, 2, new ExpandingWallModel());

        controller.step();

        assertEquals(ElementType.EMPTY, typeAt(2, 2));
        for (int x = 3; x <= 5; x++) {
            assertEquals(ElementType.EXPANDING_WALL, typeAt(x, 2), "x " + x);
        }
        assertEquals(ElementType.EMPTY, typeAt(6, 2));

        controller.step();

        assertEquals(ElementType.EMPTY, typeAt(1, 2));
        for (int x = 2; x <= 6; x++) {
            assertEquals(ElementType.EXPANDING_WALL, typeAt(x, 2), "x " + x);
        }
        assertEquals(ElementType.EMPTY, typeAt(7, 2));
    }

    @Test
    void wallGrowingOnlyLeftGrowsOneCellPerRound() {
        put(4, 2, new ExpandingWallModel());
        put(5, 2, new SteelWallModel());

        controller.step();

        assertEquals(ElementType.EXPANDING_WALL, typeAt(3, 2));
        assertEquals(ElementType.EMPTY, typeAt(2, 2));
    }

    @Test
    void boulderAboveAWallGrowingLeftStillFalls() {
        put(4, 3, new ExpandingWallModel());
        put(5, 3, new SteelWallModel());
        put(4, 1, new BoulderModel(false));

        controller.step();

        assertEquals(ElementType.EMPTY, typeAt(4, 1));
        assertEquals(ElementType.BOULDER, typeAt(4, 2));
    }

    @Test
    void boulderBelowANewWallStillFalls() {
        put(4, 2, new ExpandingWallModel());
        put(5, 2, new SteelWallModel());
        put(3, 3, new BoulderModel(false));

        controller.step();

        assertEquals(ElementType.EXPANDING_WALL, typeAt(3, 2));
        assertEquals(ElementType.EMPTY, typeAt(3, 3));
        assertEquals(ElementType.BOULDER, typeAt(3, 4));
    }

    @Test
    void boulderSlidingLeftMovesOneCellPerRound() {
        put(4, 2, new BoulderModel(false));
        put(4, 3, new BoulderModel(false));
        put(4, 4, new SteelWallModel());

        controller.step();

        assertEquals(ElementType.BOULDER, typeAt(3, 3));
        assertEquals(ElementType.EMPTY, typeAt(3, 4));

        controller.step();

        assertEquals(ElementType.EMPTY, typeAt(3, 3));
        assertEquals(ElementType.BOULDER, typeAt(3, 4));
    }
}
