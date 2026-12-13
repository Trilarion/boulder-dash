package boulderdash.models;

import org.junit.jupiter.api.Test;

import javafx.scene.image.Image;

import static org.junit.jupiter.api.Assertions.*;

class DiamondModelTest {

    @Test
    void constructorLoadsAFrameSprite() {
        assertNotNull(new DiamondModel().getSprite());
    }

    @Test
    void updateAdvancesToTheNextFrame() {
        DiamondModel diamond = new DiamondModel();

        diamond.update(100);
        Image firstFrame = diamond.getSprite();
        diamond.update(199);
        assertSame(firstFrame, diamond.getSprite());
        diamond.update(200);

        assertNotSame(firstFrame, diamond.getSprite());
    }

    @Test
    void animationRepeatsAfterEightFrames() {
        DiamondModel diamond = new DiamondModel();

        diamond.update(100);
        Image firstFrame = diamond.getSprite();
        for (long t = 200; t <= 800; t += 100) {
            diamond.update(t);
            assertNotSame(firstFrame, diamond.getSprite(), "time " + t);
        }

        diamond.update(900);
        assertSame(firstFrame, diamond.getSprite());
    }

    @Test
    void diamondIsDestructibleAndMoving() {
        DiamondModel diamond = new DiamondModel();

        assertTrue(diamond.isDestructible());
        assertTrue(diamond.isMoving());
    }
}
