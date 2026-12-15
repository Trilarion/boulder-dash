package boulderdash.client.service;

import javafx.animation.AnimationTimer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Calls the ticks of a game at a steady rate, on the JavaFX thread. As everything happens on this thread, a level is
 * never changed while it is painted.
 */
public final class GameTimer {
    private final TickSchedule schedule;
    // null while the timer is not running
    private @Nullable AnimationTimer timer;

    /**
     * @param onTick Called on every tick
     */
    public GameTimer(@NotNull Runnable onTick) {
        schedule = new TickSchedule(onTick);
    }

    /**
     * Starts the timer, if it is not running
     */
    public void start() {
        if (timer != null) {
            return;
        }
        schedule.start(System.nanoTime());
        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                // called for every displayed frame, not at the rate of the ticks
                schedule.advanceTo(System.nanoTime());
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
            schedule.stop();
        }
    }
}
