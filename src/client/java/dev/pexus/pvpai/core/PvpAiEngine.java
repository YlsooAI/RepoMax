package dev.pexus.pvpai.core;

import dev.pexus.pvpai.aim.AimController;
import dev.pexus.pvpai.combat.CombatController;
import dev.pexus.pvpai.config.ModConfig;
import dev.pexus.pvpai.inventory.InventoryManager;
import dev.pexus.pvpai.movement.MovementController;
import dev.pexus.pvpai.perception.PerceptionSystem;
import dev.pexus.pvpai.security.PrivateUseGuard;
import dev.pexus.pvpai.strategy.AiState;
import dev.pexus.pvpai.strategy.StrategySystem;
import dev.pexus.pvpai.target.TargetSelector;
import dev.pexus.pvpai.world.PlayerSnapshot;
import dev.pexus.pvpai.world.WorldState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;

/**
 * Central event-driven coordinator for the PvP AI.
 *
 * <p>This class connects the independent perception, targeting, strategy,
 * aiming, movement, inventory and combat modules. It is called once at the
 * end of each client tick.</p>
 */
public final class PvpAiEngine {

    private final ModConfig config;

    private final WorldState worldState;
    private final PerceptionSystem perceptionSystem;
    private final TargetSelector targetSelector;
    private final AimController aimController;
    private final MovementController movementController;
    private final CombatController combatController;
    private final StrategySystem strategySystem;
    private final PrivateUseGuard privateUseGuard;

    private boolean enabled;
    private boolean environmentAllowed;

    private long tickCounter;
    private long latestTickNanos;

    /**
     * Creates and connects all AI subsystems.
     *
     * @param config loaded mod configuration
     */
    public PvpAiEngine(ModConfig config) {
        this.config = config;

        this.worldState = new WorldState();

        InventoryManager inventoryManager =
                new InventoryManager(config);

        this.perceptionSystem = new PerceptionSystem(
                config,
                worldState
        );

        this.targetSelector = new TargetSelector(config);
        this.aimController = new AimController(config);

        this.movementController =
                new MovementController(config);

        this.combatController = new CombatController(
                config,
                inventoryManager
        );

        this.strategySystem =
                new StrategySystem(config);

        this.privateUseGuard =
                new PrivateUseGuard(config);

        this.enabled = config.enabledByDefault;
    }

    /**
     * Runs one complete AI update.
     *
     * @param client active Minecraft client
     */
    public void tick(MinecraftClient client) {
        long startNanos = System.nanoTime();

        tickCounter++;

        perceptionSystem.tick(
                client,
                tickCounter
        );

        if (client.player == null
                || client.world == null) {
            environmentAllowed = false;
            clearActiveControl(client);
            finishTick(startNanos);
            return;
        }

        environmentAllowed =
                privateUseGuard.isAllowed(client);

        boolean active =
                enabled && environmentAllowed;

        if (!active) {
            clearActiveControl(client);

            strategySystem.update(
                    worldState,
                    null,
                    false
            );

            finishTick(startNanos);
            return;
        }

        PlayerSnapshot target =
                targetSelector.select(worldState);

        AiState state = strategySystem.update(
                worldState,
                target,
                true
        );

        if (target != null) {
            aimController.tick(
                    client.player,
                    target
            );
        } else {
            aimController.clear();
        }

        movementController.tick(
                client,
                state,
                target,
                tickCounter
        );

        if (state == AiState.FIGHT) {
            combatController.tick(
                    client,
                    target
            );
        }

        finishTick(startNanos);
    }

    /**
     * Toggles automation.
     *
     * <p>Disabling is always permitted. Enabling is permitted only in an
     * integrated world or on an explicitly allowlisted server.</p>
     *
     * @param client active Minecraft client
     */
    public void toggle(MinecraftClient client) {
        if (enabled) {
            enabled = false;
            clearActiveControl(client);

            sendStatusMessage(
                    client,
                    "PvP AI disabled"
            );

            return;
        }

        if (!privateUseGuard.isAllowed(client)) {
            enabled = false;
            environmentAllowed = false;

            sendStatusMessage(
                    client,
                    "PvP AI blocked: this server is not allowlisted"
            );

            return;
        }

        enabled = true;
        environmentAllowed = true;

        sendStatusMessage(
                client,
                "PvP AI enabled"
        );
    }

    /**
     * Releases movement and clears target-dependent state.
     */
    private void clearActiveControl(
            MinecraftClient client
    ) {
        movementController.release(client.options);
        targetSelector.clear();
        aimController.clear();
    }

    /**
     * Records how long the current controller tick took.
     */
    private void finishTick(long startNanos) {
        latestTickNanos =
                System.nanoTime() - startNanos;
    }

    /**
     * Displays a short message above the hotbar.
     */
    private void sendStatusMessage(
            MinecraftClient client,
            String message
    ) {
        if (client.player == null) {
            return;
        }

        client.player.sendMessage(
                Text.literal(message),
                true
        );
    }

    /**
     * Returns whether the controller toggle is enabled.
     */
    public boolean enabled() {
        return enabled;
    }

    /**
     * Returns whether the controller is currently able to operate.
     */
    public boolean active() {
        return enabled && environmentAllowed;
    }

    /**
     * Returns whether the current environment passed the private-use guard.
     */
    public boolean environmentAllowed() {
        return environmentAllowed;
    }

    /**
     * Returns a description of the current authorization state.
     */
    public String authorizationDescription(
            MinecraftClient client
    ) {
        return privateUseGuard.describe(client);
    }

    /**
     * Returns the shared world-state cache.
     */
    public WorldState worldState() {
        return worldState;
    }

    /**
     * Returns the current target.
     */
    public PlayerSnapshot target() {
        return targetSelector.current();
    }

    /**
     * Returns the current strategy state.
     */
    public AiState state() {
        return strategySystem.current();
    }

    /**
     * Returns the latest predicted target position.
     */
    public Vec3d predictedPosition() {
        return aimController.predictedPosition();
    }

    /**
     * Returns the latest movement intent.
     */
    public Vec3d movementVector() {
        return movementController.movementVector();
    }

    /**
     * Returns whether the latest combat update attacked.
     */
    public boolean attackedThisTick() {
        return combatController.attackedThisTick();
    }

    /**
     * Returns whether an attack was held because of a blocking shield.
     */
    public boolean shieldBlockingAttack() {
        return combatController.shieldBlockingAttack();
    }

    /**
     * Returns the latest AI update duration in milliseconds.
     */
    public double tickMillis() {
        return latestTickNanos / 1_000_000.0;
    }

    /**
     * Returns whether the debug overlay should be displayed.
     */
    public boolean overlayEnabled() {
        return config.debugOverlay;
    }

    /**
     * Changes debug-overlay visibility.
     */
    public void setOverlayEnabled(boolean enabled) {
        config.debugOverlay = enabled;
    }
}