package boulderdash.models;

import org.junit.jupiter.api.Test;

import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.*;

class MagicWallModelTest {

    @Test
    void magicWallIsNotDestructibleOrMoving() {
        MagicWallModel wall = new MagicWallModel();

        assertFalse(wall.isDestructible());
        assertFalse(wall.isMoving());
        assertFalse(wall.isAnimate(), "the wall animates itself in update(), not via the animate flag");
    }

    @Test
    void frameChangesOnlyAfterTheAnimationSpeedHasElapsed() {
        MagicWallModel wall = new MagicWallModel();
        BufferedImage before = wall.getSprite();

        wall.update(99);
        assertSame(before, wall.getSprite(), "no frame change before 100 ms");

        wall.update(100);
        BufferedImage afterFirstStep = wall.getSprite();
        assertNotSame(before, afterFirstStep);

        wall.update(150);
        assertSame(afterFirstStep, wall.getSprite(), "no frame change 50 ms after the last step");

        wall.update(200);
        assertNotSame(afterFirstStep, wall.getSprite());
    }

    @Test
    void animationWrapsAroundWithoutFailing() {
        MagicWallModel wall = new MagicWallModel();

        // 4 frames: running well past the end must not throw.
        for (long t = 100; t <= 2000; t += 100) {
            wall.update(t);
        }

        assertNotNull(wall.getSprite());
    }
}
