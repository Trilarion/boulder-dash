package boulderdash.models;

import boulderdash.controllers.BoulderAndDiamondController;
import boulderdash.controllers.RockfordUpdateController;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class LevelModelStopTest {

    @Test
    void stopEndsAllGameThreads() throws Exception {
        Set<Thread> before = new HashSet<>(Thread.getAllStackTraces().keySet());

        // a game consists of the model and these two controllers, each with its own thread
        LevelModel level = new LevelModel("01", null);
        new BoulderAndDiamondController(level, null);
        new RockfordUpdateController(level);

        Set<Thread> started = new HashSet<>(Thread.getAllStackTraces().keySet());
        started.removeAll(before);
        assertTrue(started.size() >= 3, "started " + started);

        level.stop();

        for (Thread thread : started) {
            thread.join(2000);
            assertFalse(thread.isAlive(), "still running: " + thread);
        }
        assertFalse(level.isGameRunning());
    }
}
