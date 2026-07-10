package dev.pexus.pvpai.world;

import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Reusable world-state cache populated by the perception system.
 *
 * <p>The internal player list is retained between ticks to avoid creating
 * a new list every perception update.</p>
 */
public final class WorldState {

    private final ArrayList<PlayerSnapshot> players =
            new ArrayList<>(16);

    private final List<PlayerSnapshot> playerView =
            Collections.unmodifiableList(players);

    private long tick;
    private float localHealth;
    private float attackCooldown;
    private Vec3d localVelocity = Vec3d.ZERO;
    private boolean obstacleAhead;

    /**
     * Returns the mutable list used by the perception system.
     *
     * <p>Other systems should use {@link #players()} instead.</p>
     *
     * @return mutable internal player list
     */
    public ArrayList<PlayerSnapshot> mutablePlayers() {
        return players;
    }

    /**
     * Returns a read-only view of perceived players.
     *
     * @return nearby player snapshots
     */
    public List<PlayerSnapshot> players() {
        return playerView;
    }

    /**
     * Returns the current AI tick.
     */
    public long tick() {
        return tick;
    }

    /**
     * Returns the local player's health.
     */
    public float localHealth() {
        return localHealth;
    }

    /**
     * Returns the local player's normalized attack cooldown.
     */
    public float attackCooldown() {
        return attackCooldown;
    }

    /**
     * Returns the local player's velocity.
     */
    public Vec3d localVelocity() {
        return localVelocity;
    }

    /**
     * Returns whether the local player has collided with an obstacle.
     */
    public boolean obstacleAhead() {
        return obstacleAhead;
    }

    /**
     * Updates information belonging to the local player.
     *
     * @param tick current AI tick
     * @param health local player health
     * @param cooldown local attack cooldown
     * @param velocity local velocity
     * @param obstacleAhead whether an obstacle was detected
     */
    public void updateMeta(
            long tick,
            float health,
            float cooldown,
            Vec3d velocity,
            boolean obstacleAhead
    ) {
        this.tick = tick;
        this.localHealth = health;
        this.attackCooldown = cooldown;
        this.localVelocity = velocity;
        this.obstacleAhead = obstacleAhead;
    }

    /**
     * Clears all cached state when no world or player is active.
     */
    public void clear() {
        players.clear();
        tick = 0L;
        localHealth = 0.0f;
        attackCooldown = 0.0f;
        localVelocity = Vec3d.ZERO;
        obstacleAhead = false;
    }
}