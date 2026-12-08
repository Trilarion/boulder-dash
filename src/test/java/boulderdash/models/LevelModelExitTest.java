package boulderdash.models;

import boulderdash.helpers.LevelStore;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The exit that appears after the last diamond must stay on the field, and not under Rockford.
 */
class LevelModelExitTest {

    @TempDir
    Path userDir;

    private String previousDirectory;

    @BeforeEach
    void writeTinyLevel() throws Exception {
        previousDirectory = System.setProperty(LevelStore.DIRECTORY_PROPERTY, userDir.toString());

        // three cells, so that a random exit would often hit the two Rockford moves between
        Files.writeString(userDir.resolve("level51.xml"), """
                <bd-level><size><width>3</width><height>1</height></size><grid state="initial"><line index="0">
                <item index="0"><sprite name="rockford"/></item>
                <item index="1"><sprite name="diamond"/></item>
                <item index="2"><sprite name="black"/></item>
                </line></grid></bd-level>
                """);
    }

    @AfterEach
    void restoreDirectory() {
        if (previousDirectory == null) {
            System.clearProperty(LevelStore.DIRECTORY_PROPERTY);
        } else {
            System.setProperty(LevelStore.DIRECTORY_PROPERTY, previousDirectory);
        }
    }

    @Test
    void exitStaysOnTheFieldAndDoesNotEndTheGameAtOnce() throws Exception {
        // the position is random, so try several times
        for (int attempt = 0; attempt < 30; attempt++) {
            LevelModel level = new LevelModel("51", null);
            level.getRockford().setCollisionDone(true); // no sound, so that no audio is needed

            level.setPositionOfRockford(2, 1);

            assertTrue(level.isGameRunning());
            assertSame(level.getRockford(), level.getDisplayableElement(2, 1));
            assertEquals(1, countExits(level));
            level.setGameRunning(false);
        }
    }

    @Test
    void collectingAFurtherDiamondAddsNoSecondExit() throws Exception {
        // the position is random, and a second exit could land on the first one, so try several times
        for (int attempt = 0; attempt < 10; attempt++) {
            LevelModel level = new LevelModel("51", null);
            level.getRockford().setCollisionDone(true);
            level.setPositionOfRockford(2, 1); // the last diamond of the level

            // an additional diamond, like one made by a magic wall, on a cell without the exit
            int x = level.getDisplayableElement(1, 1).getType() == ElementType.DOOR ? 3 : 1;
            level.getGroundLevelModel()[x][1] = new DiamondModel();
            level.getRockford().setCollisionDone(true);
            level.setPositionOfRockford(x, 1);

            assertEquals(1, countExits(level));
            level.setGameRunning(false);
        }
    }

    private static int countExits(LevelModel level) {
        int exits = 0;
        for (int x = 0; x < level.getSizeWidth(); x++) {
            if (level.getDisplayableElement(x, 1).getType() == ElementType.DOOR) {
                exits++;
            }
        }
        return exits;
    }
}
