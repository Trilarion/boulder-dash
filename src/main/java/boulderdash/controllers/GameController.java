package boulderdash.controllers;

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
    private final AudioLoadHelper audioLoadHelper;
    private final MenuView menuView;
    private final NavigationBetweenViewController navigationBetweenViewController;
    private LevelModel levelModel;
    private boolean firstClickOnPause;
    private GameView gameView;

    /**
     * @param levelModel Level model
     */
    public GameController(@NotNull LevelModel levelModel, AudioLoadHelper audioLoadHelper, @NotNull NavigationBetweenViewController navigationBetweenViewController) {
        firstClickOnPause = true;

        this.navigationBetweenViewController = navigationBetweenViewController;

        this.levelModel = levelModel;
        this.audioLoadHelper = audioLoadHelper;
        gameView = new GameView(this, levelModel);
        menuView = navigationBetweenViewController.getMenuView();

        this.audioLoadHelper.stopMusic();
        this.audioLoadHelper.playSound("new");
    }

    /**
     * Handles the 'action performed' event
     *
     * @param event Action event
     */
    public void actionPerformed(@NotNull ActionEvent event) {
        switch (event.getActionCommand()) {
            case "pause":
                levelModel.setGamePaused(firstClickOnPause);

                firstClickOnPause = !firstClickOnPause;
                gameView.getGameFieldView().grabFocus();
                break;

            case "restart":
                if (resetGame("restart")) {
                    audioLoadHelper.playSound("new");
                }
                gameView.getGameFieldView().grabFocus();
                break;

            case "menu":
                menuView.setVisible(true);
                audioLoadHelper.startMusic("game");
                resetGame("menu");
                break;
        }
    }

    /**
     * Function to reset the game
     *
     * @return False if the level could not be loaded again, the current game then stays open
     */
    private boolean resetGame(String source) {
        if (!"restart".equals(source)) {
            gameView.dispose();
            return true;
        }

        try {
            levelModel = new LevelModel(navigationBetweenViewController.getPickedLevelIdentifier(), audioLoadHelper);
        } catch (LevelLoadException e) {
            ErrorReporter.report("The level could not be restarted", e);
            return false;
        }
        gameView.dispose();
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