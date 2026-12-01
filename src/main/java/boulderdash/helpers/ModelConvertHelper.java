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
        DisplayableElementModel element = switch (spriteName) { // TODO this is a mapping from String to Model (can be done better?)
            case "black", "Black" -> new EmptyModel();
            case "boulder", "Boulder" -> new BoulderModel(isConvertible);
            case "brickwall", "Brick Wall" -> new BrickWallModel();
            case "diamond", "Diamond" -> new DiamondModel();
            case "dirt", "Dirt" -> new DirtModel();
            case "magicwall", "Magic Wall" -> new MagicWallModel();
            case "rockford", "Rockford" -> new RockfordModel();
            case "steelwall", "Steel Wall" -> new SteelWallModel();
            case "expandingwall", "Expanding Wall" -> new ExpandingWallModel();
            default -> throw new UnknownModelException("Unknown model element > " + spriteName);
        };

        // Instantiates the sprite element matching the given sprite name

        return element;
    }

}
