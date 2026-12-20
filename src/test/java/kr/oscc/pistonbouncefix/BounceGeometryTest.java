package kr.oscc.pistonbouncefix;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BounceGeometryTest {
    @Test void contactWhenStandingOnPushedSlime() {
        assertTrue(BounceGeometry.initialContact(65, 64, 0.20));
        assertTrue(BounceGeometry.finalContact(66, 64, 0.20));
    }

    @Test void rejectsPlayersAboveAndBelowOriginalSlime() {
        assertFalse(BounceGeometry.initialContact(65.3, 64, 0.20));
        assertFalse(BounceGeometry.initialContact(64.7, 64, 0.20));
    }

    @Test void doesNotCorrectAlreadyLaunchedPlayer() {
        assertFalse(BounceGeometry.finalContact(66.3, 64, 0.20));
        assertFalse(BounceGeometry.finalContact(65.0, 64, 0.20));
    }

    @Test void acceptsSmallSurfaceRounding() {
        assertTrue(BounceGeometry.initialContact(64.8, 64, 0.20));
        assertTrue(BounceGeometry.finalContact(66.2, 64, 0.20));
    }

    @Test void requiresActualHorizontalOverlap() {
        assertTrue(BounceGeometry.horizontalContact(0.9, 1.5, 0.4, 0.9, 0, 0));
        assertFalse(BounceGeometry.horizontalContact(1.0, 1.6, 0.4, 0.9, 0, 0));
        assertFalse(BounceGeometry.horizontalContact(0.1, 0.6, 1.1, 1.7, 0, 0));
    }

    @Test void worksAtNegativeCoordinates() {
        assertTrue(BounceGeometry.horizontalContact(-3.1, -2.5, -5.5, -5.1, -3, -6));
    }

    @Test void absoluteVelocityNeverStacks() {
        assertEquals(1.0, BounceGeometry.launchVelocity(0.0, 1.0));
        assertEquals(1.0, BounceGeometry.launchVelocity(0.9, 1.0));
        assertEquals(1.0, BounceGeometry.launchVelocity(1.0, 1.0));
        assertEquals(1.4, BounceGeometry.launchVelocity(1.4, 1.0));
    }
}
