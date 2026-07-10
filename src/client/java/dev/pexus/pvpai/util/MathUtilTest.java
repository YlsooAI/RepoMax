package dev.pexus.pvpai.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Tests the standalone angle and movement math.
 */
class MathUtilTest {

    private static final float EPSILON = 0.0001f;

    @Test
    void wrapsPositiveDegrees() {
        assertEquals(
                -170.0f,
                MathUtil.wrapDegrees(190.0f),
                EPSILON
        );
    }

    @Test
    void wrapsNegativeDegrees() {
        assertEquals(
                170.0f,
                MathUtil.wrapDegrees(-190.0f),
                EPSILON
        );
    }

    @Test
    void limitsPositiveAngleStep() {
        assertEquals(
                8.0f,
                MathUtil.approachAngle(
                        0.0f,
                        90.0f,
                        8.0f
                ),
                EPSILON
        );
    }

    @Test
    void limitsNegativeAngleStep() {
        assertEquals(
                -8.0f,
                MathUtil.approachAngle(
                        0.0f,
                        -90.0f,
                        8.0f
                ),
                EPSILON
        );
    }

    @Test
    void usesShortestAngleDirection() {
        float result = MathUtil.approachAngle(
                -179.0f,
                179.0f,
                8.0f
        );

        assertEquals(
                179.0f,
                MathUtil.wrapDegrees(result),
                EPSILON
        );
    }

    @Test
    void approachesScalarWithoutOvershooting() {
        assertEquals(
                5.0f,
                MathUtil.approach(
                        2.0f,
                        5.0f,
                        10.0f
                ),
                EPSILON
        );
    }
}