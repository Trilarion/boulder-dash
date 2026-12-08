package boulderdash.models;

import boulderdash.helpers.Sound;
import org.jetbrains.annotations.NotNull;

/**
 * Represents the steelWall
 */
public class SteelWallModel extends DisplayableElementModel {
    private static final boolean isDestructible;
    private static final boolean canMove;
    private static final boolean impactExplosive;
    private static final boolean animate;
    private static final int priority;
    private static final boolean falling;
    private static final @NotNull Sound collideSound;

    /*
      Static dataset
      Specifies the physical parameters of the object
     */
    static {
        isDestructible = false;
        canMove = false;
        impactExplosive = false;
        animate = false;
        priority = 3;
        falling = false;
        collideSound = Sound.TOUCH;
    }

    public SteelWallModel() {
        super(isDestructible, canMove, ElementType.STEEL_WALL, priority, impactExplosive, animate, falling, collideSound);
        loadSprite(getSpriteName());
    }
}
