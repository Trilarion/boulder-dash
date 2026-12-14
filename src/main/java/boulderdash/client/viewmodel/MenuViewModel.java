package boulderdash.client.viewmodel;

import boulderdash.client.service.AudioService;
import boulderdash.client.service.DialogService;
import boulderdash.client.service.HelpPage;
import boulderdash.client.service.Navigator;
import boulderdash.model.InvalidLevelException;
import boulderdash.storage.LevelLoadException;
import boulderdash.storage.LevelStore;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * The menu: lets the user choose a level and start a game or the editor.
 */
public final class MenuViewModel {
    private final LevelStore store;
    private final AudioService audio;
    private final DialogService dialogs;
    private final Navigator navigator;

    private final ObservableList<String> levels = FXCollections.observableArrayList();
    private final StringProperty selectedLevel = new SimpleStringProperty();

    public MenuViewModel(@NotNull LevelStore store, @NotNull AudioService audio, @NotNull DialogService dialogs,
                         @NotNull Navigator navigator) {
        this.store = store;
        this.audio = audio;
        this.dialogs = dialogs;
        this.navigator = navigator;
    }

    /**
     * Has to be called every time the menu is shown. Lists the levels that exist now and starts the music.
     */
    public void activate() {
        String previous = selectedLevel.get();
        List<String> available = LevelLists.available(store, dialogs);
        levels.setAll(available);
        selectedLevel.set(previous != null && available.contains(previous) ? previous : available.getFirst());
        audio.startMusic();
    }

    /**
     * @return Identifiers of the levels
     */
    public @NotNull ObservableList<String> getLevels() {
        return levels;
    }

    public @NotNull StringProperty selectedLevelProperty() {
        return selectedLevel;
    }

    /**
     * Starts a game with the selected level. If it cannot be loaded, the menu stays open.
     */
    public void startGame() {
        try {
            navigator.showGame(selectedLevel.get());
        } catch (LevelLoadException | InvalidLevelException e) {
            dialogs.showError("The game could not be started", e);
        }
    }

    public void openEditor() {
        navigator.showEditor();
    }

    public void showHelp() {
        navigator.showHelp(HelpPage.CONTENTS);
    }

    public void quit() {
        navigator.quit();
    }
}
