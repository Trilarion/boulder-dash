package boulderdash.client.view;

import javafx.beans.binding.Bindings;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import javafx.stage.Stage;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

/**
 * The window that shows the user manual.
 */
public final class HelpView extends Stage {
    private static final int WIDTH_PIXELS = 700;
    private static final int HEIGHT_PIXELS = 550;

    private final WebEngine engine;

    /**
     * @param contentsPath Path of the first page of the manual in the resources
     */
    public HelpView(@NotNull String contentsPath) {
        ViewSupport.initialize(this, "Help");
        setResizable(true);

        WebView page = new WebView();
        page.setContextMenuEnabled(false);
        engine = page.getEngine();
        engine.setJavaScriptEnabled(false);

        Button back = ViewSupport.createButton("Back", () -> engine.getHistory().go(-1));
        back.disableProperty().bind(Bindings.lessThan(engine.getHistory().currentIndexProperty(), 1));
        HBox actions = new HBox(ViewSupport.SPACING,
                ViewSupport.createButton("Contents", () -> load(contentsPath)),
                back);
        actions.setPadding(new Insets(ViewSupport.SPACING));

        BorderPane root = new BorderPane(page);
        root.setTop(actions);
        setScene(new Scene(root, WIDTH_PIXELS, HEIGHT_PIXELS));
    }

    /**
     * Shows a page, and brings the window to the front if it is already open
     *
     * @param path Path of the page in the resources
     */
    public void open(@NotNull String path) {
        load(path);
        show();
        setIconified(false);
        toFront();
    }

    private void load(String path) {
        engine.load(Objects.requireNonNull(HelpView.class.getResource(path), "Page not found > " + path).toExternalForm());
    }
}
