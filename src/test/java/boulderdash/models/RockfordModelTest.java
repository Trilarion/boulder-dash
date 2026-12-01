package boulderdash.models;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RockfordModelTest {

    @Test
    void startsStayingWithASprite() {
        RockfordModel rockford = new RockfordModel();

        assertTrue(rockford.isStaying());
        assertFalse(rockford.isRunningLeft());
        assertFalse(rockford.isRunningUpOrDown());
        assertFalse(rockford.getHasExploded());
        assertNotNull(rockford.getSprite());
    }

    @Test
    void movementStatesAreMutuallyExclusive() {
        RockfordModel rockford = new RockfordModel();

        rockford.startRunningLeft();
        assertTrue(rockford.isRunningLeft());
        assertFalse(rockford.isStaying());
        assertFalse(rockford.isRunningRight());

        rockford.startRunningDown();
        assertTrue(rockford.isRunningDown());
        assertTrue(rockford.isRunningUpOrDown());
        assertFalse(rockford.isRunningLeft());

        rockford.startStaying();
        assertTrue(rockford.isStaying());
        assertFalse(rockford.isRunningUpOrDown());
    }

    @Test
    void startingAMovementResetsCollisionFlag() {
        RockfordModel rockford = new RockfordModel();
        rockford.setCollisionDone(true);

        rockford.startRunningRight();

        assertFalse(rockford.isCollisionDone());
    }
}
