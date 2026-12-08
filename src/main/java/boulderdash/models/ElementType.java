package boulderdash.models;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.Optional;

/**
 * The kinds of elements on the field.
 */
public enum ElementType {
    BOULDER("boulder", "Boulder"),
    BRICK_WALL("brickwall", "Brick Wall"),
    CURSOR("cursor", null),
    DIAMOND("diamond", "Diamond"),
    DIRT("dirt", "Dirt"),
    DOOR("door", null),
    EMPTY("black", "Black"),
    EXPANDING_WALL("expandingwall", "Expanding Wall"),
    MAGIC_WALL("magicwall", "Magic Wall"),
    ROCKFORD("rockford", "Rockford"),
    STEEL_WALL("steelwall", "Steel Wall");

    private final String spriteName;
    private final String label;

    ElementType(String spriteName, String label) {
        this.spriteName = spriteName;
        this.label = label;
    }

    /**
     * @return Name used in level files and for the image
     */
    public @NotNull String spriteName() {
        return spriteName;
    }

    /**
     * @return Name shown in the editor, null if the editor cannot place the element
     */
    public @Nullable String label() {
        return label;
    }

    /**
     * @param name Sprite name or editor label
     * @return Matching type
     */
    public static @NotNull Optional<ElementType> fromName(@NotNull String name) {
        return Arrays.stream(values())
                .filter(type -> type.spriteName.equals(name) || name.equals(type.label))
                .findFirst();
    }
}
