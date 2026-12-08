package boulderdash.controllers;

import boulderdash.helpers.Sound;
import boulderdash.helpers.ErrorReporter;
import boulderdash.exceptions.LevelLoadException;
import boulderdash.helpers.AudioLoadHelper;
import boulderdash.models.LevelModel;
import boulderdash.views.GameView;
import boulderdash.views.MenuView;
import org.jetbrains.annotations.NotNull;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * This system creates the view.
 * The game loop is also handled there.
 */
public class GameController implements ActionListener {
    public static final String PAUSE_COMMAND = "pause";
    public static final String RESTART_COMMAND = "restart";
    public static final String MENU_COMMAND = "menu";

    private final AudioLoadHelper audioLoadHelper;
    private final MenuView menuView;
    private final NavigationBetweenViewController navigationBetweenViewController;
    private LevelModel levelModel;
    private GameView gameView;

    /**
     * @param levelModel Level model
     */
    public GameController(@NotNull LevelModel levelModel, AudioLoadHelper audioLoadHelper, @NotNull NavigationBetweenViewController navigationBetweenViewController) {
        this.navigationBetweenViewController = navigationBetweenViewController;

        this.levelModel = levelModel;
        this.audioLoadHelper = audioLoadHelper;
        gameView = new GameView(this, levelModel);
        menuView = navigationBetweenViewController.getMenuView();

        this.audioLoadHelper.stopMusic();
        this.audioLoadHelper.playSound(Sound.NEW);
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
                levelModel.stop();
                gameView.dispose();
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
        levelModel.stop();
        gameView.dispose();
        levelModel = nextLevelModel;
        gameView = new GameView(this, levelModel);
        gameView.setVisible(true);
        return true;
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