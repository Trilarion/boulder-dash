package boulderdash.client.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TickScheduleTest {

    private static final long TICK = TickSchedule.TICK_NANOS;

    private int ticks;
    private final TickSchedule schedule = new TickSchedule(() -> ticks++);

    /** Advances the schedule and returns how many ticks this did. */
    private int ticksUntil(long time) {
        int before = ticks;
        schedule.advanceTo(time);
        return ticks - before;
    }

    @ParameterizedTest
    // the last one overflows between the first and the second tick, which are 25 ms apart
    @ValueSource(longs = {0, -5, 123_456_789, Long.MAX_VALUE - 30_000_000})
    void ticksAtASteadyRate(long start) {
        schedule.start(start);

        assertEquals(0, ticksUntil(start));
        assertEquals(0, ticksUntil(start + TICK - 1));
        assertEquals(1, ticksUntil(start + TICK));
        assertEquals(0, ticksUntil(start + TICK));
        assertEquals(0, ticksUntil(start + 2 * TICK - 1));
        assertEquals(1, ticksUntil(start + 2 * TICK));
    }

    @Test
    void framesAtAnotherRateDoNotChangeTheRateOfTheTicks() {
        schedule.start(0);

        // frames that are a bit longer than a tick
        long frame = TICK * 5 / 4;
        for (int i = 1; i <= 80; i++) {
            schedule.advanceTo(i * frame);
        }

        assertEquals(80 * frame / TICK, ticks);
    }

    @ParameterizedTest
    @CsvSource({"1, 1", "2, 2", "3, 3", "4, 3", "1000, 3"})
    void atMostTwoLateTicksAreMadeUpFor(int elapsed, int expected) {
        schedule.start(0);

        assertEquals(expected, ticksUntil(elapsed * TICK));
    }

    @Test
    void continuesAtTheNormalRateAfterALongDelay() {
        schedule.start(0);
        long late = 1000 * TICK + TICK / 2;
        schedule.advanceTo(late);

        assertEquals(0, ticksUntil(late + TICK - 1));
        assertEquals(1, ticksUntil(late + TICK));
        assertEquals(1, ticksUntil(late + 2 * TICK));
    }

    @Test
    void onlyTicksWhileItIsStarted() {
        assertEquals(0, ticksUntil(10 * TICK));

        schedule.start(10 * TICK);
        schedule.stop();
        assertEquals(0, ticksUntil(20 * TICK));

        // the time while it was stopped is not made up for
        schedule.start(30 * TICK);
        assertEquals(0, ticksUntil(31 * TICK - 1));
        assertEquals(1, ticksUntil(31 * TICK));
    }

    @Test
    void stoppingDuringATickDropsTheLateOnes() {
        TickSchedule[] stopping = new TickSchedule[1];
        stopping[0] = new TickSchedule(() -> {
            ticks++;
            stopping[0].stop();
        });
        stopping[0].start(0);

        stopping[0].advanceTo(3 * TICK);

        assertEquals(1, ticks);
    }
}
