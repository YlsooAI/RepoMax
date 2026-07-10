package dev.pexus.pvpai.movement;

import dev.pexus.pvpai.config.ModConfig;
import dev.pexus.pvpai.strategy.AiState;
import dev.pexus.pvpai.world.PlayerSnapshot;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.GameOptions;
import net.minecraft.util.math.Vec3d;

/**
 * Controls chasing, retreating, sprinting, strafing and basic obstacle
 * avoidance through Minecraft's normal movement key bindings.
 */
public final class MovementController {

    private final ModConfig config;

    private boolean strafeRight;
    private long nextStrafeSwitchTick;

    private Vec3d movementVector = Vec3d.ZERO;

    /**
     * Creates the movement controller.
     *
     * @param config mod configuration
     */
    public MovementController(ModConfig config) {
        this.config = config;
    }

    /**
     * Updates movement inputs for the current AI state.
     *
     * @param client active Minecraft client
     * @param state current strategy state
     * @param target selected target
     * @param tick current AI tick
     */
    public void tick(
            MinecraftClient client,
            AiState state,
            PlayerSnapshot target,
            long tick
    ) {
        ClientPlayerEntity self = client.player;

        release(client.options);

        if (self == null || target == null) {
            movementVector = Vec3d.ZERO;
            return;
        }

        double distance =
                Math.sqrt(target.squaredDistance());

        updateStrafeDirection(tick);

        boolean moveForward = shouldMoveForward(
                state,
                distance,
                target
        );

        boolean moveBackward = shouldMoveBackward(
                state,
                distance
        );

        /*
         * Backward movement takes priority. The controller should never press
         * forward and backward simultaneously.
         */
        if (moveBackward) {
            moveForward = false;
        }

        boolean shouldStrafe =
                shouldStrafe(state, target);

        applyMovementInputs(
                client.options,
                moveForward,
                moveBackward,
                shouldStrafe
        );

        applySprint(
                client,
                moveForward,
                moveBackward
        );

        applyObstacleAvoidance(
                client.options,
                self,
                moveForward
        );

        updateDebugMovementVector(
                moveForward,
                moveBackward,
                shouldStrafe,
                self.horizontalCollision
        );
    }

    /**
     * Determines whether the controller should move toward the target.
     */
    private boolean shouldMoveForward(
            AiState state,
            double distance,
            PlayerSnapshot target
    ) {
        if (state == AiState.RETREAT
                || state == AiState.HEAL) {
            return false;
        }

        if (state == AiState.CHASE
                || state == AiState.RE_ENGAGE) {
            return true;
        }

        if (state == AiState.FIGHT) {
            return distance
                    > config.movement.fightDistance;
        }

        /*
         * Continue closing distance when line of sight is temporarily lost.
         */
        return !target.visible()
                && distance
                > config.movement.backAwayDistance;
    }

    /**
     * Determines whether the controller should create distance.
     */
    private boolean shouldMoveBackward(
            AiState state,
            double distance
    ) {
        if (state == AiState.RETREAT
                || state == AiState.HEAL) {
            return true;
        }

        return state == AiState.FIGHT
                && distance
                < config.movement.backAwayDistance;
    }

    /**
     * Determines whether lateral movement should be active.
     */
    private boolean shouldStrafe(
            AiState state,
            PlayerSnapshot target
    ) {
        if (!config.movement.strafe) {
            return false;
        }

        if (!target.visible()) {
            return false;
        }

        return state == AiState.FIGHT
                || state == AiState.CHASE
                || state == AiState.RE_ENGAGE;
    }

    /**
     * Periodically changes strafe direction.
     */
    private void updateStrafeDirection(long tick) {
        if (tick < nextStrafeSwitchTick) {
            return;
        }

        strafeRight = !strafeRight;

        nextStrafeSwitchTick = tick + Math.max(
                4,
                config.movement.strafeSwitchTicks
        );
    }

    /**
     * Applies forward, backward and lateral key states.
     */
    private void applyMovementInputs(
            GameOptions options,
            boolean moveForward,
            boolean moveBackward,
            boolean shouldStrafe
    ) {
        options.forwardKey.setPressed(moveForward);
        options.backKey.setPressed(moveBackward);

        if (!shouldStrafe) {
            options.leftKey.setPressed(false);
            options.rightKey.setPressed(false);
            return;
        }

        options.leftKey.setPressed(!strafeRight);
        options.rightKey.setPressed(strafeRight);
    }

    /**
     * Enables sprinting while actively pursuing the target.
     */
    private void applySprint(
            MinecraftClient client,
            boolean moveForward,
            boolean moveBackward
    ) {
        ClientPlayerEntity self = client.player;

        if (self == null) {
            return;
        }

        boolean shouldSprint =
                config.movement.sprint
                        && moveForward
                        && !moveBackward
                        && !self.horizontalCollision
                        && !self.isSneaking()
                        && !self.isUsingItem()
                        && self.getHungerManager()
                        .getFoodLevel() > 6;

        client.options.sprintKey.setPressed(
                shouldSprint
        );

        self.setSprinting(shouldSprint);
    }

    /**
     * Performs lightweight obstacle avoidance.
     *
     * <p>This basic milestone jumps when the player is moving forward,
     * standing on the ground and colliding horizontally. It is not intended
     * to replace full pathfinding.</p>
     */
    private void applyObstacleAvoidance(
            GameOptions options,
            ClientPlayerEntity self,
            boolean moveForward
    ) {
        boolean shouldJump =
                moveForward
                        && self.horizontalCollision
                        && self.isOnGround();

        options.jumpKey.setPressed(shouldJump);
    }

    /**
     * Stores a movement-intent vector for the debug overlay.
     *
     * <p>This is a local intent vector rather than an absolute world-space
     * velocity. Positive Z represents forward movement and positive X
     * represents rightward movement.</p>
     */
    private void updateDebugMovementVector(
            boolean moveForward,
            boolean moveBackward,
            boolean shouldStrafe,
            boolean jumping
    ) {
        double forwardAmount;

        if (moveForward) {
            forwardAmount = 1.0;
        } else if (moveBackward) {
            forwardAmount = -1.0;
        } else {
            forwardAmount = 0.0;
        }

        double strafeAmount = 0.0;

        if (shouldStrafe) {
            strafeAmount = strafeRight
                    ? 1.0
                    : -1.0;
        }

        movementVector = new Vec3d(
                strafeAmount,
                jumping ? 1.0 : 0.0,
                forwardAmount
        );
    }

    /**
     * Releases every movement key controlled by this module.
     *
     * @param options Minecraft game options
     */
    public void release(GameOptions options) {
        options.forwardKey.setPressed(false);
        options.backKey.setPressed(false);
        options.leftKey.setPressed(false);
        options.rightKey.setPressed(false);
        options.jumpKey.setPressed(false);
        options.sprintKey.setPressed(false);

        movementVector = Vec3d.ZERO;
    }

    /**
     * Returns the latest movement intent for the debug overlay.
     *
     * @return movement intent
     */
    public Vec3d movementVector() {
        return movementVector;
    }
}