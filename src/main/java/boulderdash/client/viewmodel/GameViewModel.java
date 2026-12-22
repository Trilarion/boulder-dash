package boulderdash.client.viewmodel;

import boulderdash.client.service.AudioService;
import boulderdash.client.service.DialogService;
import boulderdash.client.service.HelpPage;
import boulderdash.client.service.Navigator;
import boulderdash.client.service.Sound;
import boulderdash.model.Direction;
import boulderdash.model.Game;
import boulderdash.model.GameEvent;
import boulderdash.model.InvalidLevelException;
import boulderdash.model.Level;
import boulderdash.storage.LevelLoadException;
import boulderdash.storage.LevelStore;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyBooleanWrapper;
import javafx.beans.property.ReadOnlyIntegerProperty;
import javafx.beans.property.ReadOnlyIntegerWrapper;
import javafx.beans.property.ReadOnlyLongProperty;
import javafx.beans.property.ReadOnlyLongWrapper;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.OptionalInt;
import java.util.Random;

/**
 * A running game. Turns what happens in it into sounds, and can start the level again.
 */
public final class GameViewModel {
    private final LevelStore store;
    private final String levelId;
    private final AudioService audio;
    private final DialogService dialogs;
    private final Navigator navigator;

    private Game game;

    private final ReadOnlyIntegerWrapper score = new ReadOnlyIntegerWrapper();
    private final ReadOnlyIntegerWrapper remainingDiamonds = new ReadOnlyIntegerWrapper();
    // null without a time limit
    private final ReadOnlyObjectWrapper<Integer> remainingSeconds = new ReadOnlyObjectWrapper<>();
    private final ReadOnlyBooleanWrapper paused = new ReadOnlyBooleanWrapper();
    private final ReadOnlyLongWrapper revision = new ReadOnlyLongWrapper();

    /**
     * @param levelId Level to play
     * @throws LevelLoadException    if the level cannot be loaded
     * @throws InvalidLevelException if the level cannot be played
     */
    public GameViewModel(@NotNull LevelStore store, @NotNull String levelId, @NotNull AudioService audio,
                         @NotNull DialogService dialogs, @NotNull Navigator navigator)
            throws LevelLoadException, InvalidLevelException {
        this.store = store;
        this.levelId = levelId;
        this.audio = audio;
        this.dialogs = dialogs;
        this.navigator = navigator;
        startGame();
        audio.stopMusic();
        audio.play(Sound.NEW);
    }

    private void startGame() throws LevelLoadException, InvalidLevelException {
        // not RandomGenerator.getDefault(), which needs a module that the packaged game does not contain
        game = new Game(store.load(levelId), new Random(), this::handle);
        update();
    }

    private void handle(GameEvent event) {
        switch (event) {
            case DIAMOND_COLLECTED -> audio.play(Sound.COIN);
            case WALL_BUMPED -> audio.play(Sound.TOUCH);
            case ROCKFORD_HIT, TIME_UP -> audio.play(Sound.DIE);
            case WON, LOST -> navigator.showResult(Objects.requireNonNull(game.getResult()));
        }
    }

    private void update() {
        score.set(game.getScore());
        remainingDiamonds.set(game.getRemainingDiamonds());
        OptionalInt seconds = game.getRemainingSeconds();
        remainingSeconds.set(seconds.isPresent() ? seconds.getAsInt() : null);
        updatePaused();
        revision.set(revision.get() + 1);
    }

    private void updatePaused() {
        // a game that has ended cannot be paused
        paused.set(game.isPaused() && game.isRunning());
    }

    /**
     * Advances the game. Has to be called at a steady rate.
     */
    public void tick() {
        long before = game.getTicks();
        game.tick();
        if (game.getTicks() != before) {
            update();
        }
    }

    public @NotNull ReadOnlyIntegerProperty scoreProperty() {
        return score.getReadOnlyProperty();
    }

    public @NotNull ReadOnlyIntegerProperty remainingDiamondsProperty() {
        return remainingDiamonds.getReadOnlyProperty();
    }

    /**
     * @return Seconds until the game is lost, null if the level has no time limit
     */
    public @NotNull ReadOnlyObjectProperty<Integer> remainingSecondsProperty() {
        return remainingSeconds.getReadOnlyProperty();
    }

    /**
     * @return Whether the game is paused
     */
    public @NotNull ReadOnlyBooleanProperty pausedProperty() {
        return paused.getReadOnlyProperty();
    }

    /**
     * @return Changes whenever the level has to be drawn again
     */
    public @NotNull ReadOnlyLongProperty revisionProperty() {
        return revision.getReadOnlyProperty();
    }

    public @NotNull Level getLevel() {
        return game.getLevel();
    }

    /**
     * @return Direction in which Rockford runs, null if he stands
     */
    public @Nullable Direction getRockfordDirection() {
        return game.getRockfordDirection();
    }

    /**
     * @return Number of ticks since the start of the game, for animations
     */
    public long getTicks() {
        return game.getTicks();
    }

    /**
     * Lets Rockford run in a direction
     *
     * @param direction Direction
     */
    public void run(@NotNull Direction direction) {
        game.run(direction);
    }

    /**
     * Lets Rockford stand
     */
    public void stand() {
        game.stand();
    }

    /**
     * Pauses the game or continues it
     */
    public void togglePause() {
        game.setPaused(!game.isPaused());
        updatePaused();
    }

    /**
     * Starts the level again. If it cannot be loaded again, the current game goes on.
     */
    public void restart() {
        try {
            startGame();
        } catch (LevelLoadException | InvalidLevelException e) {
            dialogs.showError("The level could not be restarted", e);
            return;
        }
        audio.play(Sound.NEW);
    }

    /**
     * Pauses the game and opens the help. The player continues the game with {@link #togglePause()}.
     */
    public void showHelp() {
        game.setPaused(true);
        updatePaused();
        // the help window takes the keyboard, so the release of a pressed key would not be noticed
        game.stand();
        navigator.showHelp(HelpPage.PLAYING);
    }

    /**
     * Leaves the game and goes back to the menu
     */
    public void showMenu() {
        navigator.showMenu();
    }
}
