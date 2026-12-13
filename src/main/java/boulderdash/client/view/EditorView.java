package boulderdash.client.view;

import boulderdash.client.viewmodel.EditorViewModel;
import boulderdash.model.ElementType;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.jetbrains.annotations.NotNull;

/**
 * The window of the level editor.
 */
public final class EditorView extends Stage {
    private static final int PICKER_PADDING = 20;
    private static final int PICKER_SPACING = 6;

    private final EditorViewModel viewModel;
    private final LevelCanvas canvas = new LevelCanvas();

    public EditorView(@NotNull EditorViewModel viewModel) {
        this.viewModel = viewModel;
        ViewSupport.initialize(this, "Level Editor");
        ViewSupport.exitOnClose(this);

        canvas.setOnKeyPressed(this::keyPressed);
        viewModel.revisionProperty().addListener((property, previous, current) -> draw());
        draw();

        VBox controls = new VBox(createElementPicker(), createActions());
        controls.setAlignment(Pos.CENTER);
        // clicking a button takes the focus
        controls.addEventHandler(ActionEvent.ACTION, e -> canvas.requestFocus());

        BorderPane root = new BorderPane(canvas);
        root.setLeft(controls);
        setScene(new Scene(root));
        canvas.requestFocus();
    }

    private VBox createElementPicker() {
        ToggleGroup group = new ToggleGroup();
        VBox picker = new VBox(PICKER_SPACING,
                createElementButton("Boulder", ElementType.BOULDER, group),
                createElementButton("Diamond", ElementType.DIAMOND, group),
                createElementButton("Dirt", ElementType.DIRT, group),
                createElementButton("Brick Wall", ElementType.BRICK_WALL, group),
                createElementButton("Expanding Wall", ElementType.EXPANDING_WALL, group),
                createElementButton("Magic Wall", ElementType.MAGIC_WALL, group),
                createElementButton("Steel Wall", ElementType.STEEL_WALL, group),
                createElementButton("Rockford", ElementType.ROCKFORD, group));
        picker.setPadding(new Insets(PICKER_PADDING));
        return picker;
    }

    private RadioButton createElementButton(String label, ElementType type, ToggleGroup group) {
        RadioButton button = new RadioButton(label);
        button.setToggleGroup(group);
        button.setFocusTraversable(false);
        button.setOnAction(e -> viewModel.pick(type));
        return button;
    }

    private HBox createActions() {
        ComboBox<String> levelSelector = new ComboBox<>(viewModel.getLevels());
        levelSelector.valueProperty().bindBidirectional(viewModel.selectedLevelProperty());
        levelSelector.setOnHidden(e -> canvas.requestFocus());

        HBox actions = new HBox(ViewSupport.SPACING,
                levelSelector,
                ViewSupport.createButton("Save", viewModel::save),
                ViewSupport.createButton("Delete", viewModel::delete),
                ViewSupport.createButton("New level", viewModel::newLevel),
                ViewSupport.createButton("Menu", viewModel::showMenu),
                ViewSupport.createButton("Help", viewModel::showHelp));
        actions.setPadding(new Insets(ViewSupport.SPACING));
        // the arrow keys and space belong to the level
        actions.getChildren().forEach(node -> node.setFocusTraversable(false));
        return actions;
    }

    private void keyPressed(KeyEvent e) {
        switch (e.getCode()) {
            case SPACE -> viewModel.place();
            case SHIFT -> viewModel.toggleContinuous();
            default -> ViewSupport.toDirection(e.getCode()).ifPresent(viewModel::moveCursor);
        }
        // otherwise the arrow keys would also move the keyboard focus
        e.consume();
    }

    private void draw() {
        canvas.draw(viewModel.getLevel(), viewModel.getCursor());
    }
}
