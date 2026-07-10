package dev.pexus.pvpai.util;

/**
 * Allocation-free mathematical utility methods.
 */
public final class MathUtil {

    private MathUtil() {
    }

    /**
     * Wraps an angle to the range [-180, 180).
     *
     * @param degrees input angle
     * @return wrapped angle
     */
    public static float wrapDegrees(float degrees) {
        float value = degrees % 360.0f;

        if (value >= 180.0f) {
            value -= 360.0f;
        }

        if (value < -180.0f) {
            value += 360.0f;
        }

        return value;
    }

    /**
     * Moves one angle toward another using the shortest direction.
     *
     * @param current current angle
     * @param target target angle
     * @param maximumStep maximum change
     * @return adjusted angle
     */
    public static float approachAngle(
            float current,
            float target,
            float maximumStep
    ) {
        float difference = wrapDegrees(target - current);
        float limited = clamp(difference, -maximumStep, maximumStep);

        return current + limited;
    }

    /**
     * Moves a scalar value toward a target by a maximum step.
     *
     * @param current current value
     * @param target target value
     * @param maximumStep maximum change
     * @return adjusted value
     */
    public static float approach(
            float current,
            float target,
            float maximumStep
    ) {
        float difference = target - current;
        float limited = clamp(difference, -maximumStep, maximumStep);

        return current + limited;
    }

    /**
     * Restricts a value to a range.
     */
    public static float clamp(float value, float minimum, float maximum) {
        return Math.max(minimum, Math.min(maximum, value));
    }

    /**
     * Returns the square of a value.
     */
    public static double squared(double value) {
        return value * value;
    }
}