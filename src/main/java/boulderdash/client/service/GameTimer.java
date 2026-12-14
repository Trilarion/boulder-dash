package boulderdash.client.service;

import boulderdash.model.Game;
import javafx.animation.AnimationTimer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.TimeUnit;

/**
 * Calls the ticks of a game at a steady rate, on the JavaFX thread. As everything happens on this thread, a level is
 * never changed while it is painted.
 */
public final class GameTimer {
    static final long TICK_NANOS = TimeUnit.SECONDS.toNanos(1) / Game.TICKS_PER_SECOND;

    /**
     * Ticks that can be made up for if the timer is late. Further ones are dropped, so that the game does not
     * jump ahead after the application was blocked, e.g. while the computer was asleep.
     */
    private static final int MAX_LATE_TICKS = 2;

    private final Runnable onTick;
    // null while the timer is not running
    private @Nullable AnimationTimer timer;
    private long nextTickTime;

    /**
     * @param onTick Called on every tick
     */
    public GameTimer(@NotNull Runnable onTick) {
        this.onTick = onTick;
    }

    /**
     * Starts the timer, if it is not running
     */
    public void start() {
        if (timer != null) {
            return;
        }
        nextTickTime = System.nanoTime() + TICK_NANOS;
        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                // called for every displayed frame, not at the rate of the ticks
                advanceTo(System.nanoTime());
            }
        };
        timer.start();
    }

    /**
     * Stops the timer
     */
    public void stop() {
        if (timer != null) {
            timer.stop();
            timer = null;
        }
    }

    /**
     * Does the ticks that are due
     *
     * @param time Current time (ns)
     */
    private void advanceTo(long time) {
        for (int i = dueTicks(nextTickTime, time); i > 0 && timer != null; i--) {
            nextTickTime += TICK_NANOS;
            onTick.run();
        }
        if (time - nextTickTime >= 0) {
            // too late to catch up, drop the missed ticks
            nextTickTime = time + TICK_NANOS;
        }
    }

    /**
     * Gets how many ticks to do now, at most one regular tick and {@link #MAX_LATE_TICKS} late ones
     *
     * @param nextTickTime Time of the next tick (ns)
     * @param time         Current time (ns)
     * @return Number of ticks
     */
    static int dueTicks(long nextTickTime, long time) {
        long late = time - nextTickTime;
        return late < 0 ? 0 : (int) Math.min(late / TICK_NANOS, MAX_LATE_TICKS) + 1;
    }
}
