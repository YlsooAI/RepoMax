package dev.pexus.pvpai.util;

import net.minecraft.util.math.Vec3d;

/**
 * Short-horizon constant-velocity target prediction.
 */
public final class PredictionUtil {

    private PredictionUtil() {
    }

    /**
     * Estimates a future position.
     *
     * @param position current position
     * @param velocity current velocity per tick
     * @param ticksAhead prediction horizon
     * @param vertical whether vertical velocity should be considered
     * @return predicted position
     */
    public static Vec3d predict(
            Vec3d position,
            Vec3d velocity,
            double ticksAhead,
            boolean vertical
    ) {
        double predictedY = vertical
                ? velocity.y * ticksAhead
                : 0.0;

        return position.add(
                velocity.x * ticksAhead,
                predictedY,
                velocity.z * ticksAhead
        );
    }
}