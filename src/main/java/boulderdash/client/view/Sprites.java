package boulderdash.client.view;

import boulderdash.model.Direction;
import boulderdash.model.ElementType;
import javafx.scene.image.Image;
import javafx.scene.image.WritableImage;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * The images of the elements. Animated ones consist of several frames, and which one is shown only depends on the
 * number of ticks since the start of the game.
 */
final class Sprites {
    /**
     * Width and height of a cell (pixels)
     */
    static final int SIZE = 16;

    /**
     * Ticks one animation frame is shown
     */
    static final int FRAME_TICKS = 4;

    private static final String DIRECTORY = "/drawable/field/";
    private static final String EXTENSION = ".gif";
    private static final String CURSOR = "cursor";
    private static final int BLACK = 0xFF000000;

    // layout of the sprite sheets (pixels)
    private static final int FRAME_SPACING = 24;
    private static final int ROCKFORD_MARGIN = 7;
    private static final int ROCKFORD_FRONT_Y = 7;
    private static final int ROCKFORD_STANDING_Y = 79;
    private static final int ROCKFORD_LEFT_Y = 103;
    private static final int ROCKFORD_RIGHT_Y = 127;
    private static final int ROCKFORD_FRAMES = 8;
    private static final int DIAMOND_FRAMES = 8;
    private static final int MAGIC_WALL_FRAMES = 4;

    private final Map<ElementType, List<Image>> elements = new EnumMap<>(ElementType.class);
    private final Map<Direction, List<Image>> rockfordRunning = new EnumMap<>(Direction.class);
    private final Image cursor = withoutBlack(load(CURSOR));

    Sprites() {
        for (ElementType type : ElementType.values()) {
            Image sheet = load(type.id());
            elements.put(type, switch (type) {
                case DIAMOND -> frames(sheet, 0, 0, DIAMOND_FRAMES);
                case MAGIC_WALL -> frames(sheet, 0, 0, MAGIC_WALL_FRAMES);
                case ROCKFORD -> {
                    List<Image> front = frames(sheet, ROCKFORD_MARGIN, ROCKFORD_FRONT_Y, 1);
                    rockfordRunning.put(Direction.UP, front);
                    rockfordRunning.put(Direction.DOWN, front);
                    rockfordRunning.put(Direction.LEFT, frames(sheet, ROCKFORD_MARGIN, ROCKFORD_LEFT_Y, ROCKFORD_FRAMES));
                    rockfordRunning.put(Direction.RIGHT, frames(sheet, ROCKFORD_MARGIN, ROCKFORD_RIGHT_Y, ROCKFORD_FRAMES));
                    yield frames(sheet, ROCKFORD_MARGIN, ROCKFORD_STANDING_Y, ROCKFORD_FRAMES);
                }
                default -> List.of(sheet);
            });
        }
    }

    private static Image load(String name) {
        String path = DIRECTORY + name + EXTENSION;
        Image image = new Image(Objects.requireNonNull(Sprites.class.getResourceAsStream(path), "Image not found > " + path));
        if (image.isError()) {
            throw new IllegalStateException("Image could not be read > " + path, image.getException());
        }
        return image;
    }

    /**
     * Makes the inside of the cursor transparent, as it would hide the element below
     */
    private static Image withoutBlack(Image image) {
        int width = (int) image.getWidth();
        int height = (int) image.getHeight();
        WritableImage result = new WritableImage(width, height);
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                int color = image.getPixelReader().getArgb(x, y);
                result.getPixelWriter().setArgb(x, y, color == BLACK ? 0 : color);
            }
        }
        return result;
    }

    private static List<Image> frames(Image sheet, int x, int y, int count) {
        List<Image> frames = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            frames.add(new WritableImage(sheet.getPixelReader(), x + i * FRAME_SPACING, y, SIZE, SIZE));
        }
        return frames;
    }

    /**
     * @param type              Kind of the element
     * @param rockfordDirection Direction in which Rockford runs, null if he stands
     * @param tick              Ticks since the start of the game
     * @return Image to show
     */
    @NotNull Image get(@NotNull ElementType type, @Nullable Direction rockfordDirection, long tick) {
        List<Image> frames = type == ElementType.ROCKFORD && rockfordDirection != null
                ? rockfordRunning.get(rockfordDirection) : elements.get(type);
        return frames.get((int) (tick / FRAME_TICKS % frames.size()));
    }

    /**
     * @return Image of the editor cursor
     */
    @NotNull Image cursor() {
        return cursor;
    }
}
