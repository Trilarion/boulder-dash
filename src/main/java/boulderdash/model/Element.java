package boulderdash.model;

import org.jetbrains.annotations.NotNull;

/**
 * An element in a cell of a level.
 */
public final class Element {
    private final ElementType type;
    private final boolean convertible;
    private boolean falling;

    /**
     * @param type        Kind of the element
     * @param convertible Whether a magic wall turns it into a diamond, only has a meaning for boulders
     */
    public Element(@NotNull ElementType type, boolean convertible) {
        this.type = type;
        this.convertible = convertible;
    }

    /**
     * @param type Kind of the element
     */
    public Element(@NotNull ElementType type) {
        this(type, false);
    }

    public @NotNull ElementType getType() {
        return type;
    }

    public boolean isConvertible() {
        return convertible;
    }

    public boolean isFalling() {
        return falling;
    }

    public void setFalling(boolean falling) {
        this.falling = falling;
    }
}
