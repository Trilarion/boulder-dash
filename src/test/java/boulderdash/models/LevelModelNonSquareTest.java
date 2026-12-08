package boulderdash.models;

import boulderdash.Options;
import boulderdash.helpers.LevelStore;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Width and height must not be mixed up, which only shows on levels that are not square.
 */
class LevelModelNonSquareTest {

    private static final int WIDTH = 20;
    private static final int HEIGHT = 3;

    @TempDir
    Path userDir;

    private String previousDirectory;

    @BeforeEach
    void writeWideLevel() throws Exception {
        previousDirectory = System.setProperty(LevelStore.DIRECTORY_PROPERTY, userDir.toString());

        // Rockford top left, a diamond next to it, otherwise empty
        StringBuilder xml = new StringBuilder("<bd-level><size><width>" + WIDTH + "</width><height>" + HEIGHT
                + "</height></size><grid state=\"initial\">");
        for (int y = 0; y < HEIGHT; y++) {
            xml.append("<line index=\"").append(y).append("\">");
            for (int x = 0; x < WIDTH; x++) {
                String name = y == 0 && x == 0 ? "rockford" : y == 0 && x == 1 ? "diamond" : "black";
                xml.append("<item index=\"").append(x).append("\"><sprite name=\"").append(name).append("\"/></item>");
            }
            xml.append("</line>");
        }
        Files.writeString(userDir.resolve("level50.xml"), xml.append("</grid></bd-level>"));
    }

    @AfterEach
    void restoreDirectory() {
        if (previousDirectory == null) {
            System.clearProperty(LevelStore.DIRECTORY_PROPERTY);
        } else {
            System.setProperty(LevelStore.DIRECTORY_PROPERTY, previousDirectory);
        }
    }

    /** Moves Rockford without a collision sound, so that no audio is needed. */
    private static void move(LevelModel level, int x, int y) {
        level.getRockford().setCollisionDone(true);
        level.setPositionOfRockford(x, y);
    }

    @Test
    void rockfordCanMoveFurtherRightThanTheLevelIsHigh() throws Exception {
        LevelModel level = new LevelModel("50", null);

        move(level, WIDTH, 2);

        assertEquals(WIDTH, level.getRockfordPositionX());
        assertEquals(2, level.getRockfordPositionY());
        level.setGameRunning(false);
    }

    @Test
    void exitAppearsAnywhereAcrossTheWidth() throws Exception {
        int rightmostExit = 0;

        // the position is random, so try several times
        for (int attempt = 0; attempt < 20; attempt++) {
            LevelModel level = new LevelModel("50", null);

            move(level, 2, Options.BORDER_SIZE); // collects the only diamond

            for (int x = 0; x < level.getSizeWidth(); x++) {
                for (int y = 0; y < level.getSizeHeight(); y++) {
                    if (level.getDisplayableElement(x, y).getType() == ElementType.DOOR) {
                        rightmostExit = Math.max(rightmostExit, x);
                    }
                }
            }
            level.setGameRunning(false);
        }

        assertTrue(rightmostExit > HEIGHT + 2 * Options.BORDER_SIZE, "rightmost exit column " + rightmostExit);
    }
}
