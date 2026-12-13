package boulderdash.app;

import boulderdash.client.service.ErrorReporter;
import boulderdash.client.service.FxAudioService;
import boulderdash.client.service.FxDialogService;
import boulderdash.storage.LevelStore;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;

/**
 * The JavaFX application. It creates the services and opens the menu.
 */
public class BoulderDashApplication extends Application {

    /**
     * @param primaryStage Not used, every view is a window of its own
     */
    @Override
    public void start(Stage primaryStage) {
        ErrorReporter.enableDialogs();
        try {
            new WindowNavigator(LevelStore.getDefault(), new FxAudioService(), new FxDialogService()).showMenu();
        } catch (RuntimeException e) {
            // the application exits when the error dialog is closed
            ErrorReporter.report("The game could not be started", e);
            return;
        }
        // there can be no open window for a moment while switching between views, the main windows exit explicitly
        Platform.setImplicitExit(false);
    }
}
