package boulderdash.models;

import boulderdash.controllers.BoulderAndDiamondController;
import boulderdash.controllers.GameLoop;
import boulderdash.controllers.RockfordUpdateController;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class LevelModelStopTest {

    @Test
    void aGameStartsNoThreads() throws Exception {
        Set<Thread> before = new HashSet<>(Thread.getAllStackTraces().keySet());

        // a game consists of the model, the two controllers and the loop, which runs on the event thread
        LevelModel level = new LevelModel("01", null);
        RockfordUpdateController rockfordController = new RockfordUpdateController(level);
        BoulderAndDiamondController boulderController = new BoulderAndDiamondController(level, null);
        new GameLoop(level, rockfordController, boulderController, won -> fail("no result expected"));

        Set<Thread> started = new HashSet<>(Thread.getAllStackTraces().keySet());
        started.removeAll(before);
        assertTrue(started.isEmpty(), "started " + started);
    }

    @Test
    void stopEndsTheGame() throws Exception {
        LevelModel level = new LevelModel("01", null);

        level.stop();

        assertFalse(level.isGameRunning());
    }
}
