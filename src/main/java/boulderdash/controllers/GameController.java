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

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Creates the view and the game loop of a game, and handles the buttons of the game view.
 */
public class GameController implements ActionListener {
    public static final String PAUSE_COMMAND = "pause";
    public static final String RESTART_COMMAND = "restart";
    public static final String MENU_COMMAND = "menu";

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
        gameView.dispose();
    }

    /**
     * Handles the 'action performed' event
     *
     * @param event Action event
     */
    public void actionPerformed(@NotNull ActionEvent event) {
        switch (event.getActionCommand()) {
            case PAUSE_COMMAND:
                levelModel.setGamePaused(!levelModel.getGamePaused());

                gameView.getGameFieldView().grabFocus();
                break;

            case RESTART_COMMAND:
                if (restartGame()) {
                    audioLoadHelper.playSound(Sound.NEW);
                }
                gameView.getGameFieldView().grabFocus();
                break;

            case MENU_COMMAND:
                menuView.setVisible(true);
                audioLoadHelper.startMusic(AudioLoadHelper.GAME_MUSIC);
                stopGame();
                break;
        }
    }

    /**
     * Starts the current level again
     *
     * @return False if the level could not be loaded again, the current game then stays open
     */
    private boolean restartGame() {
        LevelModel nextLevelModel;
        try {
            nextLevelModel = new LevelModel(navigationBetweenViewController.getPickedLevelIdentifier(), audioLoadHelper);
        } catch (LevelLoadException e) {
            ErrorReporter.report("The level could not be restarted", e);
            return false;
        }
        stopGame();
        startGame(nextLevelModel);
        gameView.setVisible(true);
        return true;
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
     * Gets the audio load helper instance
     */
    public AudioLoadHelper getAudioLoadHelper() {
        return audioLoadHelper;
    }

    /**
     * Return the game view
     */
    public GameView getGameView() {
        return gameView;
    }

}