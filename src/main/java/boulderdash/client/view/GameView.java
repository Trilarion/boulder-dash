package boulderdash.client.view;

import boulderdash.client.service.GameTimer;
import boulderdash.client.viewmodel.GameViewModel;
import javafx.beans.binding.Bindings;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Background;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import org.jetbrains.annotations.NotNull;

/**
 * The window of a game. The game runs as long as it is open.
 */
public final class GameView extends Stage {
    private static final String PAUSED_STYLE = "-fx-background-color: rgba(0, 0, 0, 0.75); -fx-text-fill: white;"
            + " -fx-font-size: 24px; -fx-font-weight: bold; -fx-padding: 8px 24px;";

    private final GameViewModel viewModel;
    private final LevelCanvas canvas = new LevelCanvas();

    public GameView(@NotNull GameViewModel viewModel) {
        this.viewModel = viewModel;
        ViewSupport.initialize(this, "Game");
        ViewSupport.placeTopLeft(this);
        ViewSupport.exitOnClose(this);

        canvas.setOnKeyPressed(this::keyPressed);
        canvas.setOnKeyReleased(e -> viewModel.stand());
        viewModel.revisionProperty().addListener((property, previous, current) -> draw());
        draw();

        HBox actions = new HBox(ViewSupport.SPACING,
                ViewSupport.createButton("Restart", viewModel::restart),
                ViewSupport.createButton("Pause", viewModel::togglePause),
                ViewSupport.createButton("Help", viewModel::showHelp),
                ViewSupport.createButton("Menu", viewModel::showMenu));
        actions.setAlignment(Pos.CENTER);
        actions.setPadding(new Insets(ViewSupport.SPACING));
        // the arrow keys and space belong to the level
        actions.getChildren().forEach(node -> node.setFocusTraversable(false));
        // clicking a button takes the focus
        actions.addEventHandler(ActionEvent.ACTION, e -> canvas.requestFocus());

        BorderPane root = new BorderPane(new StackPane(canvas, createPausedLabel()));
        root.setTop(createInformationPanel());
        root.setBottom(actions);
        setScene(new Scene(root));
        canvas.requestFocus();

        GameTimer timer = new GameTimer(viewModel::tick);
        setOnShown(e -> timer.start());
        setOnHidden(e -> timer.stop());
    }

    private StackPane createInformationPanel() {
        Label text = new Label();
        text.textProperty().bind(Bindings.concat("Score : ", viewModel.scoreProperty(),
                "\nRemaining diamonds : ", viewModel.remainingDiamondsProperty(),
                Bindings.createStringBinding(this::describeRemainingTime, viewModel.remainingSecondsProperty())));
        StackPane panel = new StackPane(text);
        panel.setBackground(Background.fill(Color.WHITE));
        panel.setPadding(new Insets(ViewSupport.SPACING));
        return panel;
    }

    /**
     * Lies on top of the level, so that the window keeps its size
     */
    private Label createPausedLabel() {
        Label label = new Label("Paused");
        label.setStyle(PAUSED_STYLE);
        label.setMouseTransparent(true);
        label.visibleProperty().bind(viewModel.pausedProperty());
        return label;
    }

    private String describeRemainingTime() {
        Integer seconds = viewModel.remainingSecondsProperty().get();
        return seconds == null ? "" : "\nTime : " + seconds;
    }

    private void keyPressed(KeyEvent e) {
        ViewSupport.toDirection(e.getCode()).ifPresent(viewModel::run);
        // otherwise the arrow keys would also move the keyboard focus
        e.consume();
    }

    private void draw() {
        canvas.draw(viewModel.getLevel(), viewModel.getRockfordDirection(), viewModel.getTicks());
    }
}
