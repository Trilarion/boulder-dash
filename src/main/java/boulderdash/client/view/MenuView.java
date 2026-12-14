package boulderdash.client.view;

import boulderdash.client.viewmodel.MenuViewModel;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import org.jetbrains.annotations.NotNull;

/**
 * The menu window.
 */
public final class MenuView extends Stage {
    private static final String MENU_IMAGE_PATH = "/drawable/app/menu_actual.jpg";

    public MenuView(@NotNull MenuViewModel viewModel) {
        ViewSupport.initialize(this, "Menu");
        ViewSupport.placeTopLeft(this);
        ViewSupport.exitOnClose(this);

        ComboBox<String> levelSelector = new ComboBox<>(viewModel.getLevels());
        levelSelector.valueProperty().bindBidirectional(viewModel.selectedLevelProperty());

        HBox actions = new HBox(ViewSupport.SPACING,
                levelSelector,
                ViewSupport.createButton("Game", viewModel::startGame),
                ViewSupport.createButton("Editor", viewModel::openEditor),
                ViewSupport.createButton("Help", viewModel::showHelp),
                ViewSupport.createButton("Quit", viewModel::quit));
        actions.setAlignment(Pos.CENTER);
        actions.setPadding(new Insets(ViewSupport.SPACING));

        BorderPane root = new BorderPane(new ImageView(ViewSupport.loadImage(MENU_IMAGE_PATH)));
        root.setBottom(actions);
        setScene(new Scene(root));
    }
}
