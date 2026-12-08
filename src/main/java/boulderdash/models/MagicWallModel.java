package boulderdash.models;

import boulderdash.Options;
import boulderdash.helpers.Sound;
import org.jetbrains.annotations.NotNull;

import java.awt.image.BufferedImage;
import java.util.ArrayList;


/**
 * Represents the magic wall.
 */
public class MagicWallModel extends DisplayableElementModel {
    private static final int FRAME_COUNT = 4;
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

    private final long speed;
    /**
     * Stores the frames
     * Used for the sprites
     */
    private ArrayList<BufferedImage> framesMagicWall;
    private long previousTime;
    private int currentFrame;


    public MagicWallModel() {
        super(isDestructible, canMove, ElementType.MAGIC_WALL, priority, impactExplosive, animate, falling, collideSound);
        currentFrame = 0;
        speed = Options.FRAME_DURATION_MILLIS;
        initSprites();
    }

    /**
     * Function to animate the sprite
     */
    public void update(long time) {
        if (time - previousTime >= speed) {
            // Update animation
            previousTime = time;

            try {
                currentFrame += 1;

                setSprite(framesMagicWall.get(currentFrame));
            } catch (IndexOutOfBoundsException e) {
                currentFrame = 0;
            }
        }
    }

    /**
     * Init the subimages
     */
    private void initSprites() {
        framesMagicWall = new ArrayList<>();
        for (int i = 0; i < FRAME_COUNT; i++) {
            framesMagicWall.add(grabSprite(loadSprite(getSpriteName()), i * FRAME_SPACING, 0, Options.SPRITE_SIZE_X, Options.SPRITE_SIZE_Y));
        }
    }
}
