package dev.pexus.pvpai.strategy;

import dev.pexus.pvpai.config.ModConfig;
import dev.pexus.pvpai.world.PlayerSnapshot;
import dev.pexus.pvpai.world.WorldState;

/**
 * Configurable finite-state policy for basic sword PvP.
 *
 * <p>The strategy system makes high-level decisions only. Camera,
 * movement, inventory and attack behavior are handled by their respective
 * controllers.</p>
 */
public final class StrategySystem {

    private final ModConfig config;

    private AiState currentState = AiState.IDLE;

    private long stateStartedTick;
    private long lastTargetTick;

    /**
     * Creates the strategy system.
     *
     * @param config mod configuration
     */
    public StrategySystem(ModConfig config) {
        this.config = config;
    }

    /**
     * Updates and returns the current finite-state machine state.
     *
     * @param world cached world state
     * @param target selected target, or {@code null}
     * @param enabled whether the controller is currently enabled
     * @return current strategy state
     */
    public AiState update(
            WorldState world,
            PlayerSnapshot target,
            boolean enabled
    ) {
        long tick = world.tick();

        if (!enabled) {
            return transitionTo(
                    AiState.IDLE,
                    tick
            );
        }

        if (target != null) {
            lastTargetTick = tick;
        }

        /*
         * Low-health decisions have the highest priority.
         */
        if (world.localHealth()
                <= config.strategy.retreatHealth) {

            if (target != null) {
                return transitionTo(
                        AiState.RETREAT,
                        tick
                );
            }

            return transitionTo(
                    AiState.HEAL,
                    tick
            );
        }

        /*
         * Remain defensive until the configured re-engagement health has
         * been reached.
         */
        if (currentState == AiState.RETREAT
                || currentState == AiState.HEAL) {

            if (world.localHealth()
                    < config.strategy.reengageHealth) {

                if (target != null) {
                    return transitionTo(
                            AiState.RETREAT,
                            tick
                    );
                }

                return transitionTo(
                        AiState.HEAL,
                        tick
                );
            }

            if (target != null) {
                return transitionTo(
                        AiState.RE_ENGAGE,
                        tick
                );
            }
        }

        if (target == null) {
            return updateWithoutTarget(tick);
        }

        return updateWithTarget(
                target,
                tick
        );
    }

    /**
     * Selects a state when no valid target is currently available.
     */
    private AiState updateWithoutTarget(long tick) {
        long ticksSinceTarget =
                tick - lastTargetTick;

        /*
         * A recently lost target enters SEARCH rather than immediately
         * becoming idle.
         */
        if (ticksSinceTarget
                <= config.strategy.lostTargetTicks) {
            return transitionTo(
                    AiState.SEARCH,
                    tick
            );
        }

        if (currentState == AiState.SEARCH) {
            long searchDuration =
                    tick - stateStartedTick;

            if (searchDuration
                    >= config.strategy.searchTicks) {
                return transitionTo(
                        AiState.IDLE,
                        tick
                );
            }

            return currentState;
        }

        /*
         * When enabled from IDLE, begin a bounded search period.
         */
        if (currentState == AiState.IDLE) {
            return transitionTo(
                    AiState.SEARCH,
                    tick
            );
        }

        return transitionTo(
                AiState.SEARCH,
                tick
        );
    }

    /**
     * Selects a state when a valid target exists.
     */
    private AiState updateWithTarget(
            PlayerSnapshot target,
            long tick
    ) {
        double distance =
                Math.sqrt(target.squaredDistance());

        if (currentState == AiState.RE_ENGAGE) {
            /*
             * Keep RE_ENGAGE for at least one tick so the movement module
             * can deliberately begin closing distance again.
             */
            if (tick == stateStartedTick) {
                return currentState;
            }
        }

        boolean outsideFightDistance =
                distance
                        > config.movement.fightDistance;

        if (outsideFightDistance
                || !target.visible()) {
            return transitionTo(
                    AiState.CHASE,
                    tick
            );
        }

        return transitionTo(
                AiState.FIGHT,
                tick
        );
    }

    /**
     * Changes state and records the transition tick.
     */
    private AiState transitionTo(
            AiState nextState,
            long tick
    ) {
        if (nextState == currentState) {
            return currentState;
        }

        currentState = nextState;
        stateStartedTick = tick;

        return currentState;
    }

    /**
     * Returns the current strategy state.
     *
     * @return current finite-state machine state
     */
    public AiState current() {
        return currentState;
    }

    /**
     * Returns the tick on which the current state began.
     *
     * @return state transition tick
     */
    public long stateStartedTick() {
        return stateStartedTick;
    }

    /**
     * Resets the strategy system to IDLE.
     */
    public void reset() {
        currentState = AiState.IDLE;
        stateStartedTick = 0L;
        lastTargetTick = 0L;
    }
}