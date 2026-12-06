package boulderdash.models;

import org.junit.jupiter.api.Test;

import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.*;

class DiamondModelTest {

    @Test
    void constructorLoadsAFrameSprite() {
        assertNotNull(new DiamondModel().getSprite());
    }

    @Test
    void updateAdvancesToTheNextFrame() {
        DiamondModel diamond = new DiamondModel();

        diamond.update(1);
        BufferedImage firstFrame = diamond.getSprite();
        diamond.update(2);

        assertNotSame(firstFrame, diamond.getSprite());
    }

    @Test
    void animationWrapsAroundAfterLastFrameWithoutFailing() {
        DiamondModel diamond = new DiamondModel();

        // Frame 1 is the first frame the animation shows after construction.
        diamond.update(1);
        BufferedImage firstFrame = diamond.getSprite();

        // Frames 2..7 play; the sprite is then the last of the 8 frames.
        for (long t = 2; t <= 7; t++) {
            diamond.update(t);
        }
        BufferedImage lastFrame = diamond.getSprite();
        assertNotSame(firstFrame, lastFrame);

        // The overflowing step must not throw and keeps the last frame on screen.
        diamond.update(8);
        assertSame(lastFrame, diamond.getSprite());

        // After wrapping, the animation starts over from the first frame.
        diamond.update(9);
        assertSame(firstFrame, diamond.getSprite());
    }

    @Test
    void diamondIsDestructibleAndMoving() {
        DiamondModel diamond = new DiamondModel();

        assertTrue(diamond.isDestructible());
        assertTrue(diamond.isMoving());
    }
}
