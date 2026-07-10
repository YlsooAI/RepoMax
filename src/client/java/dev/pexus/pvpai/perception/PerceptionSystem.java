package dev.pexus.pvpai.perception;

import dev.pexus.pvpai.config.ModConfig;
import dev.pexus.pvpai.world.PlayerSnapshot;
import dev.pexus.pvpai.world.WorldState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;

/**
 * Reads nearby player information and stores it in a reusable world cache.
 *
 * <p>A full player-list scan is performed at the configured interval.
 * Existing tracked players are refreshed between full scans so position,
 * velocity, health and line-of-sight values remain current.</p>
 */
public final class PerceptionSystem {

    private final ModConfig config;
    private final WorldState state;

    private long nextFullScanTick;

    /**
     * Creates the perception system.
     *
     * @param config mod configuration
     * @param state world-state cache to update
     */
    public PerceptionSystem(
            ModConfig config,
            WorldState state
    ) {
        this.config = config;
        this.state = state;
    }

    /**
     * Updates the cached world state.
     *
     * @param client active Minecraft client
     * @param tick current AI tick
     */
    public void tick(MinecraftClient client, long tick) {
        ClientPlayerEntity self = client.player;

        if (self == null || client.world == null) {
            state.clear();
            nextFullScanTick = 0L;
            return;
        }

        updateLocalPlayerState(self, tick);

        if (tick < nextFullScanTick) {
            refreshTrackedPlayers(self);
            return;
        }

        nextFullScanTick = tick
                + Math.max(1, config.perception.cacheTicks);

        performFullScan(client, self);
    }

    /**
     * Updates local player values used by strategy and combat.
     */
    private void updateLocalPlayerState(
            ClientPlayerEntity self,
            long tick
    ) {
        state.updateMeta(
                tick,
                self.getHealth(),
                self.getAttackCooldownProgress(0.0f),
                self.getVelocity(),
                self.horizontalCollision
        );
    }

    /**
     * Performs a complete scan of players in the client world.
     */
    private void performFullScan(
            MinecraftClient client,
            ClientPlayerEntity self
    ) {
        ArrayList<PlayerSnapshot> output =
                state.mutablePlayers();

        output.clear();

        double scanRangeSquared =
                config.perception.scanRange
                        * config.perception.scanRange;

        Vec3d selfPosition = self.getPos();

        for (PlayerEntity player : client.world.getPlayers()) {
            if (player == self) {
                continue;
            }

            double squaredDistance = selfPosition
                    .squaredDistanceTo(player.getPos());

            if (squaredDistance > scanRangeSquared) {
                continue;
            }

            output.add(createSnapshot(
                    self,
                    player,
                    squaredDistance
            ));
        }
    }

    /**
     * Refreshes players already present in the cache.
     *
     * <p>New players are discovered during the next full scan.</p>
     */
    private void refreshTrackedPlayers(
            ClientPlayerEntity self
    ) {
        ArrayList<PlayerSnapshot> players =
                state.mutablePlayers();

        Vec3d selfPosition = self.getPos();

        for (int index = players.size() - 1;
             index >= 0;
             index--) {

            PlayerSnapshot previous = players.get(index);
            PlayerEntity player = previous.entity();

            if (player.isRemoved()) {
                players.remove(index);
                continue;
            }

            double squaredDistance = selfPosition
                    .squaredDistanceTo(player.getPos());

            players.set(
                    index,
                    createSnapshot(
                            self,
                            player,
                            squaredDistance
                    )
            );
        }
    }

    /**
     * Creates a snapshot from a live player entity.
     */
    private PlayerSnapshot createSnapshot(
            ClientPlayerEntity self,
            PlayerEntity player,
            double squaredDistance
    ) {
        return new PlayerSnapshot(
                player.getUuid(),
                player,
                player.getName().getString(),
                player.getPos(),
                player.getVelocity(),
                player.getHealth(),
                player.getAbsorptionAmount(),
                player.getArmor(),
                player.getActiveStatusEffects().size(),
                self.canSee(player),
                player.isAlive(),
                player.isInvisible(),
                self.isTeammate(player),
                player.isBlocking(),
                squaredDistance
        );
    }
}