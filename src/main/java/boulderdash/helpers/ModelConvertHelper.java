package boulderdash.helpers;

import boulderdash.exceptions.UnknownModelException;
import boulderdash.models.*;
import org.jetbrains.annotations.NotNull;

/**
 * Provides model conversion services.
 */
public class ModelConvertHelper {

    /**
     * Gets the model associated to the string
     *
     * @param spriteName Sprite name
     * @return Model associated to given sprite name
     */
    public static @NotNull DisplayableElementModel toModel(@NotNull String spriteName, boolean isConvertible) throws UnknownModelException {

        String unknown = "Unknown model element > " + spriteName;
        ElementType type = ElementType.fromName(spriteName).orElseThrow(() -> new UnknownModelException(unknown));

        return switch (type) {
            case EMPTY -> new EmptyModel();
            case BOULDER -> new BoulderModel(isConvertible);
            case BRICK_WALL -> new BrickWallModel();
            case DIAMOND -> new DiamondModel();
            case DIRT -> new DirtModel();
            case MAGIC_WALL -> new MagicWallModel();
            case ROCKFORD -> new RockfordModel();
            case STEEL_WALL -> new SteelWallModel();
            case EXPANDING_WALL -> new ExpandingWallModel();
            // only created by the game itself
            case CURSOR, DOOR -> throw new UnknownModelException(unknown);
        };
    }

}
