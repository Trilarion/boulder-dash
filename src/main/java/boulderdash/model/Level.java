package boulderdash.model;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.time.Instant;
import java.util.Optional;

/**
 * The grid of a level with its elements. A steel wall surrounds it, and every cell contains an element.
 */
public final class Level {

    /**
     * Width of the steel wall around a level, in cells
     */
    public static final int BORDER = 1;

    public static final String DEFAULT_NAME = "Unknown Level Name";

    private final Element[][] cells;
    private final int width;
    private final int height;
    private final String name;
    private final @Nullable Instant created;

    /**
     * Creates a level full of dirt
     *
     * @param innerWidth  Width without the steel wall around the level
     * @param innerHeight Height without the steel wall around the level
     * @param name        Name
     * @param created     Time of creation, null if unknown
     */
    public Level(int innerWidth, int innerHeight, @NotNull String name, @Nullable Instant created) {
        if (innerWidth < 1 || innerHeight < 1) {
            throw new IllegalArgumentException("Invalid level size > " + innerWidth + " x " + innerHeight);
        }
        this.name = name;
        this.created = created;
        width = innerWidth + 2 * BORDER;
        height = innerHeight + 2 * BORDER;
        cells = new Element[width][height];
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                cells[x][y] = new Element(isInside(new Position(x, y)) ? ElementType.DIRT : ElementType.STEEL_WALL);
            }
        }
    }

    /**
     * Creates a level full of dirt
     *
     * @param innerWidth  Width without the steel wall around the level
     * @param innerHeight Height without the steel wall around the level
     */
    public Level(int innerWidth, int innerHeight) {
        this(innerWidth, innerHeight, DEFAULT_NAME, null);
    }

    /**
     * @return Width with the steel wall around the level
     */
    public int getWidth() {
        return width;
    }

    /**
     * @return Height with the steel wall around the level
     */
    public int getHeight() {
        return height;
    }

    public @NotNull String getName() {
        return name;
    }

    /**
     * @return Time of creation, empty if unknown
     */
    public @NotNull Optional<Instant> getCreated() {
        return Optional.ofNullable(created);
    }

    /**
     * @param position Position
     * @return Whether the cell is in the level and not part of the steel wall around it
     */
    public boolean isInside(@NotNull Position position) {
        return position.x() >= BORDER && position.x() < width - BORDER
                && position.y() >= BORDER && position.y() < height - BORDER;
    }

    public @NotNull Element get(int x, int y) {
        return cells[x][y];
    }

    public @NotNull Element get(@NotNull Position position) {
        return get(position.x(), position.y());
    }

    /**
     * Replaces the element of a cell. The steel wall around the level cannot be changed.
     *
     * @param position Position inside the level
     * @param element  New element
     */
    public void set(@NotNull Position position, @NotNull Element element) {
        if (!isInside(position)) {
            throw new IllegalArgumentException("Not inside the level > " + position);
        }
        cells[position.x()][position.y()] = element;
    }

    /**
     * @param type Kind of element
     * @return Number of these elements inside the level
     */
    public int count(@NotNull ElementType type) {
        int count = 0;
        for (int x = BORDER; x < width - BORDER; x++) {
            for (int y = BORDER; y < height - BORDER; y++) {
                if (cells[x][y].getType() == type) {
                    count++;
                }
            }
        }
        return count;
    }

    /**
     * @return Position of Rockford, empty if he is not in the level
     */
    public @NotNull Optional<Position> findRockford() {
        for (int x = BORDER; x < width - BORDER; x++) {
            for (int y = BORDER; y < height - BORDER; y++) {
                if (cells[x][y].getType() == ElementType.ROCKFORD) {
                    return Optional.of(new Position(x, y));
                }
            }
        }
        return Optional.empty();
    }
}
