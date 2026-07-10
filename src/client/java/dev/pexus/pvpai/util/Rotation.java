package dev.pexus.pvpai.util;

/**
 * Immutable camera rotation represented in degrees.
 *
 * @param yaw horizontal rotation
 * @param pitch vertical rotation
 */
public record Rotation(float yaw, float pitch) {
}