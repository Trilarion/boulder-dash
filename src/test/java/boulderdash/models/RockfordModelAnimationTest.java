package boulderdash.models;

import org.junit.jupiter.api.Test;

import javafx.scene.image.Image;

import static org.junit.jupiter.api.Assertions.*;

class RockfordModelAnimationTest {

    @Test
    void speedIsOneHundredMillisecondsByDefault() {
        RockfordModel rockford = new RockfordModel();
        rockford.startRunningLeft();
        Image before = rockford.getSprite();

        rockford.update(99);
        assertSame(before, rockford.getSprite());

        rockford.update(100);
        assertNotSame(before, rockford.getSprite());
    }

    @Test
    void setSpeedChangesTheAnimationRate() {
        RockfordModel rockford = new RockfordModel();
        rockford.setSpeed(50);
        rockford.startRunningRight();
        Image before = rockford.getSprite();

        rockford.update(49);
        assertSame(before, rockford.getSprite());

        rockford.update(50);
        assertNotSame(before, rockford.getSprite());
    }

    @Test
    void standingStillBlinks() {
        RockfordModel rockford = new RockfordModel();
        Image before = rockford.getSprite();

        rockford.update(100);

        assertNotSame(before, rockford.getSprite());
    }

    @Test
    void runningAnimationWrapsAroundWithoutFailing() {
        RockfordModel rockford = new RockfordModel();
        rockford.startRunningLeft();

        // 8 frames per running cycle; run through several cycles.
        for (long t = 100; t <= 3000; t += 100) {
            rockford.update(t);
        }

        assertNotNull(rockford.getSprite());
    }

    @Test
    void runningUpHasOnlyOneFrameSoTheSpriteDoesNotChange() {
        RockfordModel rockford = new RockfordModel();
        rockford.startRunningUp();
        Image before = rockford.getSprite();

        rockford.update(100);
        rockford.update(200);

        assertSame(before, rockford.getSprite());
    }

    @Test
    void runningUpAfterRunningLeftShowsTheUpSprite() {
        RockfordModel rockford = new RockfordModel();
        Image up = rockford.getSprite();
        rockford.startRunningLeft();
        rockford.update(100);
        assertNotSame(up, rockford.getSprite());

        rockford.startRunningUp();
        rockford.update(100);

        assertSame(up, rockford.getSprite());
    }

    @Test
    void startStayingRestartsTheBlinkAnimation() {
        RockfordModel rockford = new RockfordModel();
        rockford.startStaying();
        Image firstBlink = advanceOneFrame(rockford, 100);
        rockford.update(200);

        rockford.startRunningRight();
        rockford.update(300);
        rockford.update(400);

        rockford.startStaying();
        assertSame(firstBlink, advanceOneFrame(rockford, 100),
                "staying again starts the blink cycle from its first frame");
    }

    private static Image advanceOneFrame(RockfordModel rockford, long time) {
        rockford.update(time);
        return rockford.getSprite();
    }

    @Test
    void runningUpAndDownAreExclusiveWithOtherDirections() {
        RockfordModel rockford = new RockfordModel();

        rockford.startRunningUp();
        assertTrue(rockford.isRunningUp());
        assertTrue(rockford.isRunningUpOrDown());
        assertFalse(rockford.isRunningDown());
        assertFalse(rockford.isStaying());

        rockford.startRunningDown();
        assertTrue(rockford.isRunningDown());
        assertFalse(rockford.isRunningUp());
        assertTrue(rockford.isRunningUpOrDown());
    }

    @Test
    void explosionFlagCanBeSetAndRead() {
        RockfordModel rockford = new RockfordModel();
        assertFalse(rockford.getHasExploded());

        rockford.setHasExploded(true);

        assertTrue(rockford.getHasExploded());
    }
}
