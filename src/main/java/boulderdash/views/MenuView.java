package boulderdash.views;

import boulderdash.Options;
import boulderdash.controllers.NavigationBetweenViewController;
import boulderdash.helpers.LevelSelectorHelper;
import boulderdash.ui.UIHelper;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

/**
 * Menu view
 */
public class MenuView extends Stage {
    private static final String MENU_IMAGE_PATH = "/drawable/app/menu_actual.jpg";
    private final ComboBox<String> menuLevelSelector;

    public MenuView(@NotNull NavigationBetweenViewController navigationBetweenViewController) {
        setTitle(Options.TITLE_PREFIX + "Menu");
        getIcons().add(AppIcon.load());
        UIHelper.exitOnClose(this);

        // create the view layout
        menuLevelSelector = LevelSelectorHelper.createLevelList();

        HBox actionPanel = new HBox(Options.SPACING,
                menuLevelSelector,
                UIHelper.createButton("Game", navigationBetweenViewController::openGame),
                UIHelper.createButton("Editor", navigationBetweenViewController::openEditor),
                UIHelper.createButton("Quit", navigationBetweenViewController::quit));
        actionPanel.setAlignment(Pos.CENTER);
        actionPanel.setPadding(new Insets(Options.SPACING));

        BorderPane root = new BorderPane(createMenuImage());
        root.setBottom(actionPanel);

        // the window takes the size of its content
        setScene(new Scene(root));
        setResizable(false);
        setX(Options.WINDOW_X);
        setY(Options.WINDOW_Y);

        show();
    }

    /**
     * Creates the menu image
     *
     * @return View of the menu image
     */
    private static ImageView createMenuImage() {
        String url = Objects.requireNonNull(MenuView.class.getResource(MENU_IMAGE_PATH), "Image not found > " + MENU_IMAGE_PATH).toExternalForm();
        return new ImageView(new Image(url));
    }

    /**
     * Gets the selected level identifier!
     *
     * @return Level identifier
     */
    public String getLevelIdentifier() {
        return menuLevelSelector.getValue();
    }
}
