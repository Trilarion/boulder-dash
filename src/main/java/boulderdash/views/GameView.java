package boulderdash.views;

import boulderdash.Options;
import boulderdash.controllers.GameController;
import boulderdash.models.LevelModel;
import boulderdash.ui.UIHelper;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import org.jetbrains.annotations.NotNull;

/**
 * Specifies the game view itself.
 */
public class GameView extends Stage {
    private final @NotNull GameGroundView gameGroundView;

    /**
     * @param gameController Game controller
     * @param levelModel     Level model
     */
    public GameView(@NotNull GameController gameController, @NotNull LevelModel levelModel) {
        setTitle(Options.TITLE_PREFIX + "Game");
        getIcons().add(AppIcon.load());
        UIHelper.exitOnClose(this);

        // view layout
        gameGroundView = new GameGroundView(gameController, levelModel);

        HBox actionPanel = new HBox(Options.SPACING,
                UIHelper.createButton("Restart", gameController::restart),
                UIHelper.createButton("Pause", gameController::togglePause),
                UIHelper.createButton("Menu", gameController::showMenu));
        actionPanel.setAlignment(Pos.CENTER);
        actionPanel.setPadding(new Insets(Options.SPACING));
        // the arrow keys and space belong to the game field
        actionPanel.getChildren().forEach(node -> node.setFocusTraversable(false));

        BorderPane root = new BorderPane(gameGroundView);
        root.setTop(new InformationPanel(levelModel));
        root.setBottom(actionPanel);

        // the window takes the size of its content
        setScene(new Scene(root));
        setResizable(false);
        setX(Options.WINDOW_X);
        setY(Options.WINDOW_Y);

        gameGroundView.requestFocus();
    }

    /**
     * Gets the game field view
     *
     * @return Game field view
     */
    public GameGroundView getGameFieldView() {
        return gameGroundView;
    }
}
