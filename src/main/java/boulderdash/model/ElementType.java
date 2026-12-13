package boulderdash.model;

import org.jetbrains.annotations.NotNull;

import java.util.Arrays;
import java.util.Optional;

/**
 * The kinds of elements on the field, with the properties that are the same for all elements of a kind.
 */
public enum ElementType {
    EMPTY("black", true, false),
    DIRT("dirt", true, false),
    DIAMOND("diamond", true, true),
    DOOR("door", true, false),
    BOULDER("boulder", false, false),
    BRICK_WALL("brickwall", false, true),
    MAGIC_WALL("magicwall", false, false),
    EXPANDING_WALL("expandingwall", false, false),
    STEEL_WALL("steelwall", false, false),
    ROCKFORD("rockford", false, false);

    private final String id;
    private final boolean enterable;
    private final boolean smashable;

    ElementType(String id, boolean enterable, boolean smashable) {
        this.id = id;
        this.enterable = enterable;
        this.smashable = smashable;
    }

    /**
     * @return Name used in level files and for the image
     */
    public @NotNull String id() {
        return id;
    }

    /**
     * @return Whether Rockford can move onto it
     */
    public boolean isEnterable() {
        return enterable;
    }

    /**
     * @return Whether a falling boulder or diamond destroys it
     */
    public boolean isSmashable() {
        return smashable;
    }

    /**
     * @return Whether it is any kind of wall
     */
    public boolean isWall() {
        return switch (this) {
            case BRICK_WALL, MAGIC_WALL, EXPANDING_WALL, STEEL_WALL -> true;
            default -> false;
        };
    }

    /**
     * @return Whether it falls and rolls
     */
    public boolean canFall() {
        return this == BOULDER || this == DIAMOND;
    }

    /**
     * @param id Name used in level files
     * @return Matching type
     */
    public static @NotNull Optional<ElementType> fromId(@NotNull String id) {
        return Arrays.stream(values()).filter(type -> type.id.equals(id)).findFirst();
    }
}
