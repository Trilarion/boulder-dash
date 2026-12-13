package boulderdash.client.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GameTimerTest {

    @Test
    void missedTicksAreDroppedAfterALongDelay() {
        long tick = GameTimer.TICK_NANOS;

        assertEquals(0, GameTimer.dueTicks(tick, tick - 1));
        assertEquals(1, GameTimer.dueTicks(tick, tick));
        assertEquals(2, GameTimer.dueTicks(tick, 2 * tick));
        assertEquals(3, GameTimer.dueTicks(tick, 1000 * tick));
    }
}
