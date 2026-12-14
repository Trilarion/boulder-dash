package boulderdash.app;

import boulderdash.client.service.AudioService;
import boulderdash.client.service.DialogService;
import boulderdash.client.service.HelpPage;
import boulderdash.client.service.Navigator;
import boulderdash.client.view.EditorView;
import boulderdash.client.view.GameView;
import boulderdash.client.view.HelpView;
import boulderdash.client.view.MenuView;
import boulderdash.client.view.ResultView;
import boulderdash.client.viewmodel.EditorViewModel;
import boulderdash.client.viewmodel.GameViewModel;
import boulderdash.client.viewmodel.MenuViewModel;
import boulderdash.model.GameResult;
import boulderdash.model.InvalidLevelException;
import boulderdash.storage.LevelLoadException;
import boulderdash.storage.LevelStore;
import javafx.application.Platform;
import javafx.stage.Stage;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Creates the windows with their view models. The menu, a game and the editor replace each other.
 */
final class WindowNavigator implements Navigator {
    private final LevelStore store;
    private final AudioService audio;
    private final DialogService dialogs;
    private final MenuViewModel menuViewModel;
    private final MenuView menuView;
    private @Nullable Stage mainWindow;
    // null until the help is opened, as creating it takes a moment
    private @Nullable HelpView helpView;

    WindowNavigator(@NotNull LevelStore store, @NotNull AudioService audio, @NotNull DialogService dialogs) {
        this.store = store;
        this.audio = audio;
        this.dialogs = dialogs;
        menuViewModel = new MenuViewModel(store, audio, dialogs, this);
        menuView = new MenuView(menuViewModel);
    }

    @Override
    public void showMenu() {
        menuViewModel.activate();
        replaceMainWindow(menuView);
    }

    @Override
    public void showGame(@NotNull String levelId) throws LevelLoadException, InvalidLevelException {
        replaceMainWindow(new GameView(new GameViewModel(store, levelId, audio, dialogs, this)));
    }

    @Override
    public void showEditor() {
        replaceMainWindow(new EditorView(new EditorViewModel(store, audio, dialogs, this)));
    }

    @Override
    public void showHelp(@NotNull HelpPage page) {
        if (helpView == null) {
            helpView = new HelpView(HelpPage.CONTENTS.path());
        }
        helpView.open(page.path());
    }

    @Override
    public void showResult(@NotNull GameResult result) {
        new ResultView(result).show();
    }

    @Override
    public void quit() {
        Platform.exit();
    }

    private void replaceMainWindow(Stage next) {
        Stage previous = mainWindow;
        mainWindow = next;
        next.show();
        if (previous != null) {
            previous.hide();
        }
    }
}
