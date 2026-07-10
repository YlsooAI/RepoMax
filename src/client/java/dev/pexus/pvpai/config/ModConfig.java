package dev.pexus.pvpai.config;

import java.util.ArrayList;
import java.util.List;

/**
 * Root configuration object for the PvP AI.
 *
 * <p>Public fields are used so Gson can serialize and deserialize the
 * configuration without custom adapters.</p>
 */
public final class ModConfig {

    public boolean enabledByDefault = false;
    public boolean debugOverlay = true;
    public boolean privateUseOnly = true;

    public List<String> allowedServers = new ArrayList<>(
            List.of("localhost", "127.0.0.1", "::1")
    );

    public Perception perception = new Perception();
    public Targeting targeting = new Targeting();
    public Aim aim = new Aim();
    public Movement movement = new Movement();
    public Combat combat = new Combat();
    public Strategy strategy = new Strategy();

    /**
     * Perception and world-cache settings.
     */
    public static final class Perception {

        /**
         * Maximum distance at which players are recorded.
         */
        public double scanRange = 24.0;

        /**
         * Number of ticks between complete entity scans.
         */
        public int cacheTicks = 2;
    }

    /**
     * Target-selection settings.
     */
    public static final class Targeting {

        public double maxRange = 24.0;

        /**
         * A new target must be this much closer before replacing
         * the currently locked target.
         */
        public double switchAdvantage = 2.0;

        /**
         * Minimum target lock duration.
         */
        public int lockTicks = 20;

        public boolean ignoreInvisible = true;
        public boolean ignoreTeammates = true;
    }

    /**
     * Camera and prediction settings.
     */
    public static final class Aim {

        public float maxYawDegreesPerTick = 8.0f;
        public float maxPitchDegreesPerTick = 6.0f;
        public double predictionTicks = 2.5;
        public boolean verticalPrediction = true;
    }

    /**
     * Movement-controller settings.
     */
    public static final class Movement {

        public double fightDistance = 2.75;
        public double backAwayDistance = 1.75;
        public double chaseDistance = 3.1;

        public boolean strafe = true;
        public boolean sprint = true;

        /**
         * Number of ticks before changing strafe direction.
         */
        public int strafeSwitchTicks = 18;
    }

    /**
     * Attack-controller settings.
     */
    public static final class Combat {

        public double attackRange = 3.0;
        public float minimumCooldown = 0.92f;
        public boolean requireLineOfSight = true;
        public boolean autoSelectSword = true;
    }

    /**
     * Finite-state machine settings.
     */
    public static final class Strategy {

        public float retreatHealth = 6.0f;
        public float reengageHealth = 12.0f;
        public int searchTicks = 40;
        public int lostTargetTicks = 12;
    }
}