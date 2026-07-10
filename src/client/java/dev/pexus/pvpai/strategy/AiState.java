package dev.pexus.pvpai.strategy;

/**
 * High-level finite-state machine states used by the PvP controller.
 */
public enum AiState {

    /**
     * Automation is inactive or waiting.
     */
    IDLE,

    /**
     * No current target exists, but the controller is waiting for one.
     */
    SEARCH,

    /**
     * A target exists but is too far away or not currently visible.
     */
    CHASE,

    /**
     * A visible target is within sword-fighting distance.
     */
    FIGHT,

    /**
     * Health is low and an enemy is still nearby.
     */
    RETREAT,

    /**
     * Health is low and the controller is waiting to recover.
     */
    HEAL,

    /**
     * Health has recovered enough to approach the target again.
     */
    RE_ENGAGE
}