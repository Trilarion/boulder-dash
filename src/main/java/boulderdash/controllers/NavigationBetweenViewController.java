package boulderdash.controllers;

import boulderdash.helpers.ErrorReporter;
import boulderdash.exceptions.LevelLoadException;
import boulderdash.helpers.AudioLoadHelper;
import boulderdash.models.LevelModel;
import boulderdash.views.MenuView;
import org.jetbrains.annotations.NotNull;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Controller to navigate between the different views
 */
public class NavigationBetweenViewController implements ActionListener {
    public static final String QUIT_COMMAND = "quit";
    public static final String EDITOR_COMMAND = "editor";
    public static final String GAME_COMMAND = "game";

    private final @NotNull AudioLoadHelper audioLoadHelper;
    private LevelEditorController levelEditorController;
    private MenuView menuView;
    private GameController gameController;
    private String pickedLevelIdentifier;

    public NavigationBetweenViewController() {
        audioLoadHelper = new AudioLoadHelper();

        // play initial music
        audioLoadHelper.startMusic(AudioLoadHelper.GAME_MUSIC);

        // Creation of the first view
        menuView = new MenuView(this);
    }

    /**
     * Action performed event handler
     *
     * @param event Action event
     */
    @Override
    public void actionPerformed(@NotNull ActionEvent event) {
        switch (event.getActionCommand()) {
            case QUIT_COMMAND:
                System.exit(0);
                break;

            case EDITOR_COMMAND:
                // New blank model for editor
                LevelModel levelModelForEditor = new LevelModel(audioLoadHelper);
                levelEditorController = new LevelEditorController(levelModelForEditor, this);

                levelEditorController.getLevelEditorView().setVisible(true);
                levelEditorController.getLevelEditorView().getLevelEditorGroundView().grabFocus();

                if (gameController != null) {
                    gameController.getGameView().setVisible(false);
                }

                break;

            case GAME_COMMAND:
                // Re-initialize the levelModelForGame...
                pickedLevelIdentifier = menuView.getLevelIdentifier();

                LevelModel levelModelForGame;
                try {
                    levelModelForGame = new LevelModel(pickedLevelIdentifier, audioLoadHelper);
                } catch (LevelLoadException e) {
                    ErrorReporter.report("The game could not be started", e);
                    return; // stay in the menu
                }
                gameController = new GameController(levelModelForGame, audioLoadHelper, this);

                if (levelEditorController != null) {
                    levelEditorController.getLevelEditorView().setVisible(false);
                }

                gameController.getGameView().setVisible(true);
                gameController.getGameView().getGameFieldView().grabFocus();

                break;
        }

        menuView.setVisible(false);
    }

    /**
     * Get the audio load helper
     */
    public AudioLoadHelper getAudioLoadHelper() {
        return audioLoadHelper;
    }

    /**
     * Get the first view
     */
    public MenuView getMenuView() {
        return menuView;
    }

    /**
     * Set the first view
     */
    public void setMenuView() {
        menuView = new MenuView(this);
    }

    /**
     * Get the pickedLevel
     */
    public String getPickedLevelIdentifier() {
        return pickedLevelIdentifier;
    }
}
