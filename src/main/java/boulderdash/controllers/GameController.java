package boulderdash.controllers;

import boulderdash.helpers.Sound;
import boulderdash.helpers.ErrorReporter;
import boulderdash.exceptions.LevelLoadException;
import boulderdash.helpers.AudioLoadHelper;
import boulderdash.models.LevelModel;
import boulderdash.ui.UIHelper;
import boulderdash.views.GameView;
import boulderdash.views.MenuView;
import org.jetbrains.annotations.NotNull;

/**
 * Creates the view and the game loop of a game, and handles the buttons of the game view.
 */
public class GameController {
    private final AudioLoadHelper audioLoadHelper;
    private final MenuView menuView;
    private final NavigationBetweenViewController navigationBetweenViewController;
    private LevelModel levelModel;
    private RockfordUpdateController rockfordUpdateController;
    private GameLoop gameLoop;
    private GameView gameView;

    /**
     * @param levelModel Level model
     */
    public GameController(@NotNull LevelModel levelModel, AudioLoadHelper audioLoadHelper, @NotNull NavigationBetweenViewController navigationBetweenViewController) {
        this.navigationBetweenViewController = navigationBetweenViewController;

        this.audioLoadHelper = audioLoadHelper;
        menuView = navigationBetweenViewController.getMenuView();
        startGame(levelModel);

        this.audioLoadHelper.stopMusic();
        this.audioLoadHelper.playSound(Sound.NEW);
    }

    /**
     * Creates the view and the game loop for a level and starts the loop
     *
     * @param levelModel Level model of the game
     */
    private void startGame(@NotNull LevelModel levelModel) {
        this.levelModel = levelModel;
        rockfordUpdateController = new RockfordUpdateController(levelModel);
        BoulderAndDiamondController boulderAndDiamondController = new BoulderAndDiamondController(levelModel, audioLoadHelper);
        gameView = new GameView(this, levelModel);
        gameLoop = new GameLoop(levelModel, rockfordUpdateController, boulderAndDiamondController, won -> {
            if (won) {
                UIHelper.displayWin();
            } else {
                UIHelper.displayLose();
            }
        });
        gameLoop.start();
    }

    /**
     * Ends the current game without showing a result
     */
    private void stopGame() {
        gameLoop.stop();
        levelModel.stop();
        gameView.close();
    }

    /**
     * Pauses the game or continues it
     */
    public void togglePause() {
        levelModel.setGamePaused(!levelModel.getGamePaused());
        gameView.getGameFieldView().requestFocus();
    }

    /**
     * Starts the current level again. If it cannot be loaded again, the current game stays open.
     */
    public void restart() {
        LevelModel nextLevelModel;
        try {
            nextLevelModel = new LevelModel(navigationBetweenViewController.getPickedLevelIdentifier(), audioLoadHelper);
        } catch (LevelLoadException e) {
            ErrorReporter.report("The level could not be restarted", e);
            gameView.getGameFieldView().requestFocus();
            return;
        }
        stopGame();
        startGame(nextLevelModel);
        gameView.show();
        audioLoadHelper.playSound(Sound.NEW);
    }

    /**
     * Leaves the game and goes back to the menu
     */
    public void showMenu() {
        menuView.show();
        audioLoadHelper.startMusic(AudioLoadHelper.GAME_MUSIC);
        stopGame();
    }

    /**
     * Gets the controller that applies the moves of Rockford in the current game
     *
     * @return Rockford update controller
     */
    public RockfordUpdateController getRockfordUpdateController() {
        return rockfordUpdateController;
    }

    /**
     * Return the game view
     */
    public GameView getGameView() {
        return gameView;
    }
}
