package dev.pexus.pvpai.aim;

import dev.pexus.pvpai.config.ModConfig;
import dev.pexus.pvpai.util.MathUtil;
import dev.pexus.pvpai.util.PredictionUtil;
import dev.pexus.pvpai.util.Rotation;
import dev.pexus.pvpai.util.RotationUtil;
import dev.pexus.pvpai.world.PlayerSnapshot;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.Vec3d;

/**
 * Smoothly rotates the local player toward a predicted target position.
 *
 * <p>The controller limits yaw and pitch changes each tick. This prevents
 * instant camera snapping and creates a smoother rotation toward moving
 * targets.</p>
 */
public final class AimController {

    private final ModConfig config;

    private Vec3d predictedPosition = Vec3d.ZERO;
    private Rotation desiredRotation = new Rotation(0.0f, 0.0f);

    /**
     * Creates the aim controller.
     *
     * @param config mod configuration
     */
    public AimController(ModConfig config) {
        this.config = config;
    }

    /**
     * Updates the local player's camera rotation.
     *
     * @param self local client player
     * @param target selected target
     */
    public void tick(
            ClientPlayerEntity self,
            PlayerSnapshot target
    ) {
        if (target == null || !target.alive()) {
            return;
        }

        predictedPosition = calculateAimPosition(target);

        desiredRotation = RotationUtil.lookAt(
                self.getEyePos(),
                predictedPosition
        );

        float nextYaw = MathUtil.approachAngle(
                self.getYaw(),
                desiredRotation.yaw(),
                Math.max(
                        0.1f,
                        config.aim.maxYawDegreesPerTick
                )
        );

        float nextPitch = MathUtil.approach(
                self.getPitch(),
                desiredRotation.pitch(),
                Math.max(
                        0.1f,
                        config.aim.maxPitchDegreesPerTick
                )
        );

        nextPitch = MathUtil.clamp(
                nextPitch,
                -90.0f,
                90.0f
        );

        self.setYaw(nextYaw);
        self.setPitch(nextPitch);
    }

    /**
     * Predicts where the target's upper body will be after the configured
     * number of ticks.
     */
    private Vec3d calculateAimPosition(
            PlayerSnapshot target
    ) {
        Vec3d predictedBase = PredictionUtil.predict(
                target.position(),
                target.velocity(),
                Math.max(0.0, config.aim.predictionTicks),
                config.aim.verticalPrediction
        );

        /*
         * Aim around the upper torso instead of directly at the target's
         * feet. This is intentionally below the exact eye position so small
         * vertical changes are less likely to cause exaggerated pitch motion.
         */
        double aimHeight =
                target.entity().getHeight() * 0.68;

        return predictedBase.add(
                0.0,
                aimHeight,
                0.0
        );
    }

    /**
     * Returns the most recently predicted target position.
     *
     * @return predicted target position
     */
    public Vec3d predictedPosition() {
        return predictedPosition;
    }

    /**
     * Returns the most recently calculated desired rotation.
     *
     * @return desired camera rotation
     */
    public Rotation desiredRotation() {
        return desiredRotation;
    }

    /**
     * Clears cached prediction information.
     */
    public void clear() {
        predictedPosition = Vec3d.ZERO;
        desiredRotation = new Rotation(
                0.0f,
                0.0f
        );
    }
}