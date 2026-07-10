package dev.pexus.pvpai.world;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;

import java.util.UUID;

/**
 * Immutable tick-local snapshot of a nearby player.
 *
 * <p>The entity reference is retained so other systems can interact with
 * the target, while frequently used values are cached for the current
 * perception update.</p>
 *
 * @param uuid unique player identifier
 * @param entity live Minecraft player entity
 * @param name displayed player name
 * @param position current world position
 * @param velocity current velocity
 * @param health current health
 * @param absorption current absorption health
 * @param armor total armor value
 * @param statusEffectCount number of active status effects
 * @param visible whether the local player has line of sight
 * @param alive whether the player is alive
 * @param invisible whether the player is invisible
 * @param teammate whether the player is a teammate
 * @param blocking whether the player is actively blocking
 * @param squaredDistance squared distance from the local player
 */
public record PlayerSnapshot(
        UUID uuid,
        PlayerEntity entity,
        String name,
        Vec3d position,
        Vec3d velocity,
        float health,
        float absorption,
        int armor,
        int statusEffectCount,
        boolean visible,
        boolean alive,
        boolean invisible,
        boolean teammate,
        boolean blocking,
        double squaredDistance
) {
}