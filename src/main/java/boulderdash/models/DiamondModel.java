package boulderdash.models;

import boulderdash.helpers.Sound;
import boulderdash.Options;
import org.jetbrains.annotations.NotNull;

import java.awt.image.BufferedImage;
import java.util.ArrayList;

/**
 * Represents a diamond in the game.
 */
public class DiamondModel extends DisplayableElementModel {
    private static final int FRAME_COUNT = 8;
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
        isDestructible = true;
        canMove = true;
        impactExplosive = false;
        animate = true;
        priority = 0;
        collideSound = Sound.COIN;
    }

    private long previousTime;
    private int currentFrame;
    private long speed;
    private ArrayList<BufferedImage> framesDiamond;


    public DiamondModel() {
        super(isDestructible, canMove, ElementType.DIAMOND, priority, impactExplosive, animate, false, collideSound);

        initSprites();
    }

    /**
     * Updates the sprite (animation loop)
     *
     * @param time Current time
     */
    public void update(long time) {
        if (time - previousTime >= speed) {
            // Update the animation
            previousTime = time;

            try {
                currentFrame += 1;
                setSprite(framesDiamond.get(currentFrame));
            } catch (IndexOutOfBoundsException e) {
                currentFrame = 0;
            }
        }
    }

    /**
     * Initialize the sprites
     * This is an animated element, hence this method
     */
    private void initSprites() {
        /* Initialize object sprites */
        framesDiamond = new ArrayList<>();

        for (int i = 0; i < FRAME_COUNT; i++) {
            framesDiamond.add(
                    grabSprite(loadSprite(getSpriteName()), i * FRAME_SPACING, 0, Options.SPRITE_SIZE_X, Options.SPRITE_SIZE_Y)
            );
        }
    }
}