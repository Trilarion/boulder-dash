package boulderdash.model;

import org.jetbrains.annotations.NotNull;

/**
 * A cell of a level. The steel wall around the level counts, so the first cell inside is (1, 1).
 *
 * @param x Horizontal position
 * @param y Vertical position
 */
public record Position(int x, int y) {

    /**
     * @param direction Direction
     * @return The next cell in this direction
     */
    public @NotNull Position next(@NotNull Direction direction) {
        return new Position(x + direction.dx(), y + direction.dy());
    }
}
