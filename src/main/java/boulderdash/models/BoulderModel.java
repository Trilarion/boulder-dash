package boulderdash.models;

import boulderdash.helpers.Sound;
import org.jetbrains.annotations.NotNull;

/**
 * Represents the boulders.
 */
public class BoulderModel extends DisplayableElementModel {
    private static final boolean isDestructible;
    private static final boolean canMove;
    private static final boolean impactExplosive;
    private static final boolean animate;
    private static final int priority;
    private static final @NotNull Sound collideSound;

    /*
      Static dataset
      Specifies the physical parameters of the object
     */
    static {
        isDestructible = false;
        canMove = true;
        impactExplosive = false;
        animate = true;
        priority = 2;
        collideSound = Sound.DIE;
    }

    public BoulderModel(boolean convertible) {
        super(isDestructible, canMove, ElementType.BOULDER, priority, impactExplosive, animate, false, collideSound, convertible);
        loadSprite(getSpriteName());
    }

}