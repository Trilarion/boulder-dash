package boulderdash.models;

import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GameInformationModelTest {

    @Test
    void startsWithZeroScoreAndTimer() {
        GameInformationModel model = new GameInformationModel(5);

        assertEquals(0, model.getScore());
        assertEquals(0, model.getTimer());
        assertEquals(5, model.getRemainingDiamonds());
    }

    @Test
    void incrementScoreIncreasesScoreAndNotifies() {
        GameInformationModel model = new GameInformationModel(5);
        AtomicInteger notifications = new AtomicInteger();
        model.addObserver(n -> notifications.incrementAndGet());

        model.incrementScore();
        model.incrementScore();

        assertEquals(2, model.getScore());
        assertEquals(2, notifications.get());
    }

    @Test
    void remainingDiamondsNeverGoBelowZero() {
        GameInformationModel model = new GameInformationModel(1);
        AtomicInteger notifications = new AtomicInteger();
        model.addObserver(n -> notifications.incrementAndGet());

        model.decrementRemainingDiamonds();
        model.decrementRemainingDiamonds();

        assertEquals(0, model.getRemainingDiamonds());
        assertEquals(1, notifications.get(), "no notification when nothing changed");
    }

    @Test
    void resetClearsScoreAndTimerButKeepsDiamonds() {
        GameInformationModel model = new GameInformationModel(3);
        model.setScore(42);
        model.setTimer(99);
        model.decrementRemainingDiamonds();

        model.resetInformation();

        assertEquals(0, model.getScore());
        assertEquals(0, model.getTimer());
        assertEquals(2, model.getRemainingDiamonds());
    }
}
