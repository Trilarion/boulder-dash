package boulderdash.client.view;

import boulderdash.model.Direction;
import javafx.application.Platform;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.stage.Stage;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;
import java.util.Optional;

/**
 * What the windows have in common.
 */
final class ViewSupport {

    /**
     * Space between and around buttons and texts (pixels)
     */
    static final int SPACING = 8;

    private static final String TITLE_PREFIX = "Boulder Dash | ";
    private static final int WINDOW_X = 100;
    private static final int WINDOW_Y = 100;
    private static final String ICON_PATH = "/drawable/app/app_icon.png";

    private ViewSupport() {
    }

    /**
     * Loads an image from the resources
     */
    static @NotNull Image loadImage(@NotNull String path) {
        return new Image(Objects.requireNonNull(ViewSupport.class.getResource(path), "Image not found > " + path).toExternalForm());
    }

    /**
     * Sets the title and the icon. The window takes the size of its content.
     */
    static void initialize(@NotNull Stage stage, @NotNull String title) {
        stage.setTitle(TITLE_PREFIX + title);
        stage.getIcons().add(loadImage(ICON_PATH));
        stage.setResizable(false);
    }

    /**
     * Puts a window at the top left of the screen
     */
    static void placeTopLeft(@NotNull Stage stage) {
        stage.setX(WINDOW_X);
        stage.setY(WINDOW_Y);
    }

    /**
     * Makes closing the window end the application
     */
    static void exitOnClose(@NotNull Stage stage) {
        stage.setOnCloseRequest(e -> Platform.exit());
    }

    static @NotNull Button createButton(@NotNull String name, @NotNull Runnable action) {
        Button button = new Button(name);
        button.setOnAction(e -> action.run());
        return button;
    }

    /**
     * @param key Key
     * @return Direction of an arrow key, empty for any other key
     */
    static @NotNull Optional<Direction> toDirection(@NotNull KeyCode key) {
        return Optional.ofNullable(switch (key) {
            case UP -> Direction.UP;
            case DOWN -> Direction.DOWN;
            case LEFT -> Direction.LEFT;
            case RIGHT -> Direction.RIGHT;
            default -> null;
        });
    }
}
