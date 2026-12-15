package boulderdash.client.service;

import boulderdash.model.Game;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.TimeUnit;

/**
 * Decides when the ticks of a game are due. Does not know the current time, it has to be told.
 * <p>
 * Times are in nanoseconds and can have any origin, like those of {@link System#nanoTime()}.
 */
final class TickSchedule {
    static final long TICK_NANOS = TimeUnit.SECONDS.toNanos(1) / Game.TICKS_PER_SECOND;

    /**
     * Ticks that can be made up for if the schedule is late. Further ones are dropped, so that the game does not
     * jump ahead after the application was blocked, e.g. while the computer was asleep.
     */
    private static final int MAX_LATE_TICKS = 2;

    private final Runnable onTick;
    private boolean running;
    private long nextTickTime;

    /**
     * @param onTick Called on every tick
     */
    TickSchedule(@NotNull Runnable onTick) {
        this.onTick = onTick;
    }

    /**
     * Starts the schedule, the first tick is due one tick later
     *
     * @param time Current time (ns)
     */
    void start(long time) {
        running = true;
        nextTickTime = time + TICK_NANOS;
    }

    /**
     * Stops the schedule. If called during a tick, late ticks are not made up for anymore.
     */
    void stop() {
        running = false;
    }

    /**
     * Does the ticks that are due, at most one regular tick and {@link #MAX_LATE_TICKS} late ones
     *
     * @param time Current time (ns)
     */
    void advanceTo(long time) {
        for (int i = dueTicks(time); i > 0 && running; i--) {
            nextTickTime += TICK_NANOS;
            onTick.run();
        }
        if (time - nextTickTime >= 0) {
            // too late to catch up, drop the missed ticks
            nextTickTime = time + TICK_NANOS;
        }
    }

    private int dueTicks(long time) {
        // the difference is also right if the time overflows
        long late = time - nextTickTime;
        return late < 0 ? 0 : (int) Math.min(late / TICK_NANOS, MAX_LATE_TICKS) + 1;
    }
}
