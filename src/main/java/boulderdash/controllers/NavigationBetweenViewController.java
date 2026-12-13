package boulderdash.controllers;

import boulderdash.helpers.ErrorReporter;
import boulderdash.exceptions.LevelLoadException;
import boulderdash.helpers.AudioLoadHelper;
import boulderdash.models.LevelModel;
import boulderdash.views.MenuView;
import javafx.application.Platform;
import org.jetbrains.annotations.NotNull;

/**
 * Controller to navigate between the different views
 */
public class NavigationBetweenViewController {
    private final @NotNull AudioLoadHelper audioLoadHelper;
    private MenuView menuView;
    private String pickedLevelIdentifier;

    public NavigationBetweenViewController() {
        audioLoadHelper = new AudioLoadHelper();

        // play initial music
        audioLoadHelper.startMusic(AudioLoadHelper.GAME_MUSIC);

        // Creation of the first view
        menuView = new MenuView(this);
    }

    /**
     * Ends the application
     */
    public void quit() {
        Platform.exit();
    }

    /**
     * Opens the level editor with a new level
     */
    public void openEditor() {
        LevelEditorController levelEditorController = new LevelEditorController(new LevelModel(audioLoadHelper), this);
        levelEditorController.getLevelEditorView().show();
        menuView.hide();
    }

    /**
     * Starts a game with the level selected in the menu. If it cannot be loaded, the menu stays open.
     */
    public void openGame() {
        pickedLevelIdentifier = menuView.getLevelIdentifier();

        LevelModel levelModel;
        try {
            levelModel = new LevelModel(pickedLevelIdentifier, audioLoadHelper);
        } catch (LevelLoadException e) {
            ErrorReporter.report("The game could not be started", e);
            return;
        }
        new GameController(levelModel, audioLoadHelper, this).getGameView().show();
        menuView.hide();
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
     * Opens a new menu, which lists the levels that exist now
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
