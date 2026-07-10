package dev.pexus.pvpai.util;

import net.minecraft.util.math.Vec3d;

/**
 * Utilities for calculating rotations between world positions.
 */
public final class RotationUtil {

    private RotationUtil() {
    }

    /**
     * Calculates the yaw and pitch required to look from one point
     * toward another point.
     *
     * @param origin camera position
     * @param destination target position
     * @return desired rotation
     */
    public static Rotation lookAt(Vec3d origin, Vec3d destination) {
        Vec3d difference = destination.subtract(origin);

        double horizontalDistance = Math.sqrt(
                difference.x * difference.x
                        + difference.z * difference.z
        );

        float yaw = (float) Math.toDegrees(
                Math.atan2(difference.z, difference.x)
        ) - 90.0f;

        float pitch = (float) -Math.toDegrees(
                Math.atan2(difference.y, horizontalDistance)
        );

        return new Rotation(yaw, pitch);
    }
}