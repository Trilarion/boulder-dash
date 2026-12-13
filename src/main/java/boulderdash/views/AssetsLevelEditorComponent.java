package boulderdash.views;

import boulderdash.models.ElementType;
import javafx.geometry.Insets;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.VBox;

import java.util.List;

/**
 * Lets the user pick the element to place in the level editor.
 */
public class AssetsLevelEditorComponent extends VBox {
    private static final int PADDING = 20;
    private static final int SPACING = 6;

    /**
     * Available choices
     */
    private static final List<ElementType> CHOICES = List.of(
            ElementType.BOULDER, ElementType.DIAMOND, ElementType.DIRT, ElementType.BRICK_WALL,
            ElementType.EXPANDING_WALL, ElementType.MAGIC_WALL, ElementType.STEEL_WALL, ElementType.ROCKFORD
    );

    /**
     * @param levelEditorView Level editor view
     */
    public AssetsLevelEditorComponent(LevelEditorView levelEditorView) {
        super(SPACING);
        setPadding(new Insets(PADDING));

        ToggleGroup toggleGroup = new ToggleGroup();

        for (ElementType type : CHOICES) {
            RadioButton button = new RadioButton(type.label());
            button.setToggleGroup(toggleGroup);
            button.setFocusTraversable(false);
            button.setOnAction(e -> {
                levelEditorView.setPickedBlockValue(type.label());
                levelEditorView.getLevelEditorGroundView().requestFocus();
            });
            getChildren().add(button);
        }
    }
}
