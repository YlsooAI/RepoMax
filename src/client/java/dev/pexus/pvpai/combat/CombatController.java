package dev.pexus.pvpai.combat;

import dev.pexus.pvpai.config.ModConfig;
import dev.pexus.pvpai.inventory.InventoryManager;
import dev.pexus.pvpai.world.PlayerSnapshot;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.Hand;

/**
 * Performs range-, visibility- and cooldown-aware sword attacks.
 */
public final class CombatController {

    private final ModConfig config;
    private final InventoryManager inventoryManager;

    private boolean shieldBlockingAttack;
    private boolean attackedThisTick;

    /**
     * Creates the combat controller.
     *
     * @param config mod configuration
     * @param inventoryManager inventory and weapon-selection module
     */
    public CombatController(
            ModConfig config,
            InventoryManager inventoryManager
    ) {
        this.config = config;
        this.inventoryManager = inventoryManager;
    }

    /**
     * Attempts to attack the current target.
     *
     * @param client active Minecraft client
     * @param target selected target
     * @return {@code true} when an attack was performed
     */
    public boolean tick(
            MinecraftClient client,
            PlayerSnapshot target
    ) {
        attackedThisTick = false;
        shieldBlockingAttack = false;

        ClientPlayerEntity self = client.player;

        if (self == null
                || client.interactionManager == null
                || target == null) {
            return false;
        }

        if (!isValidTarget(target)) {
            return false;
        }

        if (!isInAttackRange(target)) {
            return false;
        }

        if (config.combat.requireLineOfSight
                && !target.visible()) {
            return false;
        }

        if (!isAttackReady(self)) {
            return false;
        }

        /*
         * The basic sword-only controller avoids wasting a fully charged
         * attack against an actively blocking shield. Axe switching and
         * shield-disable tactics can be added in a later version.
         */
        if (target.blocking()) {
            shieldBlockingAttack = true;
            return false;
        }

        inventoryManager.selectBestSword(client);

        /*
         * If automatic selection is enabled but no sword exists in the
         * hotbar, do not attack with an unrelated item.
         */
        if (config.combat.autoSelectSword
                && !inventoryManager.isHoldingSword(client)) {
            return false;
        }

        client.interactionManager.attackEntity(
                self,
                target.entity()
        );

        self.swingHand(Hand.MAIN_HAND);

        attackedThisTick = true;
        return true;
    }

    /**
     * Checks basic entity validity.
     */
    private boolean isValidTarget(PlayerSnapshot target) {
        if (!target.alive()) {
            return false;
        }

        if (target.entity().isRemoved()) {
            return false;
        }

        return !target.entity().isSpectator();
    }

    /**
     * Checks the configured attack range using squared distance.
     */
    private boolean isInAttackRange(
            PlayerSnapshot target
    ) {
        double range = Math.max(
                0.0,
                config.combat.attackRange
        );

        double rangeSquared = range * range;

        return target.squaredDistance() <= rangeSquared;
    }

    /**
     * Checks Minecraft's normalized attack cooldown.
     */
    private boolean isAttackReady(
            ClientPlayerEntity self
    ) {
        float requiredCooldown = Math.max(
                0.0f,
                Math.min(
                        1.0f,
                        config.combat.minimumCooldown
                )
        );

        float currentCooldown =
                self.getAttackCooldownProgress(0.0f);

        return currentCooldown >= requiredCooldown;
    }

    /**
     * Returns whether an attack occurred during the latest combat update.
     *
     * @return attack status
     */
    public boolean attackedThisTick() {
        return attackedThisTick;
    }

    /**
     * Returns whether an attack was withheld because the target was
     * blocking with a shield.
     *
     * @return shield-blocking status
     */
    public boolean shieldBlockingAttack() {
        return shieldBlockingAttack;
    }
}