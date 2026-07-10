package dev.pexus.pvpai.target;

import dev.pexus.pvpai.config.ModConfig;
import dev.pexus.pvpai.world.PlayerSnapshot;
import dev.pexus.pvpai.world.WorldState;

import java.util.UUID;

/**
 * Selects the nearest valid player while maintaining a stable target lock.
 *
 * <p>A new target replaces the current target only when the lock duration
 * has expired and the new target is sufficiently closer.</p>
 */
public final class TargetSelector {

    private final ModConfig config;

    private PlayerSnapshot currentTarget;
    private long lockedUntilTick;

    /**
     * Creates the target selector.
     *
     * @param config mod configuration
     */
    public TargetSelector(ModConfig config) {
        this.config = config;
    }

    /**
     * Selects the target to use during the current tick.
     *
     * @param state current world-state cache
     * @return selected target, or {@code null} when none is valid
     */
    public PlayerSnapshot select(WorldState state) {
        double maximumRangeSquared =
                config.targeting.maxRange
                        * config.targeting.maxRange;

        PlayerSnapshot nearestTarget =
                findNearestValidTarget(
                        state,
                        maximumRangeSquared
                );

        PlayerSnapshot refreshedCurrentTarget =
                findCurrentTarget(
                        state,
                        maximumRangeSquared
                );

        if (refreshedCurrentTarget == null) {
            setTarget(nearestTarget, state.tick());
            return currentTarget;
        }

        currentTarget = refreshedCurrentTarget;

        if (nearestTarget == null) {
            return currentTarget;
        }

        if (nearestTarget.uuid().equals(currentTarget.uuid())) {
            return currentTarget;
        }

        if (state.tick() < lockedUntilTick) {
            return currentTarget;
        }

        double nearestDistance =
                Math.sqrt(nearestTarget.squaredDistance());

        double currentDistance =
                Math.sqrt(currentTarget.squaredDistance());

        boolean meaningfullyCloser =
                nearestDistance
                        + config.targeting.switchAdvantage
                        < currentDistance;

        if (meaningfullyCloser) {
            setTarget(nearestTarget, state.tick());
        }

        return currentTarget;
    }

    /**
     * Returns the currently selected target.
     *
     * @return current target or {@code null}
     */
    public PlayerSnapshot current() {
        return currentTarget;
    }

    /**
     * Clears the current target and lock timer.
     */
    public void clear() {
        currentTarget = null;
        lockedUntilTick = 0L;
    }

    /**
     * Finds the nearest valid target in the world-state cache.
     */
    private PlayerSnapshot findNearestValidTarget(
            WorldState state,
            double maximumRangeSquared
    ) {
        PlayerSnapshot nearest = null;

        for (PlayerSnapshot candidate : state.players()) {
            if (!isValid(candidate, maximumRangeSquared)) {
                continue;
            }

            if (nearest == null
                    || candidate.squaredDistance()
                    < nearest.squaredDistance()) {
                nearest = candidate;
            }
        }

        return nearest;
    }

    /**
     * Finds the refreshed snapshot corresponding to the current target.
     */
    private PlayerSnapshot findCurrentTarget(
            WorldState state,
            double maximumRangeSquared
    ) {
        if (currentTarget == null) {
            return null;
        }

        UUID currentUuid = currentTarget.uuid();

        for (PlayerSnapshot snapshot : state.players()) {
            if (!snapshot.uuid().equals(currentUuid)) {
                continue;
            }

            if (isValid(snapshot, maximumRangeSquared)) {
                return snapshot;
            }

            return null;
        }

        return null;
    }

    /**
     * Checks whether a player can be selected.
     */
    private boolean isValid(
            PlayerSnapshot target,
            double maximumRangeSquared
    ) {
        if (!target.alive()) {
            return false;
        }

        if (target.entity().isRemoved()) {
            return false;
        }

        if (target.entity().isSpectator()) {
            return false;
        }

        if (target.squaredDistance() > maximumRangeSquared) {
            return false;
        }

        if (config.targeting.ignoreInvisible
                && target.invisible()) {
            return false;
        }

        return !config.targeting.ignoreTeammates
                || !target.teammate();
    }

    /**
     * Applies a new target and starts a new lock period.
     */
    private void setTarget(
            PlayerSnapshot target,
            long currentTick
    ) {
        currentTarget = target;

        if (target == null) {
            lockedUntilTick = 0L;
            return;
        }

        lockedUntilTick = currentTick
                + Math.max(0, config.targeting.lockTicks);
    }
}