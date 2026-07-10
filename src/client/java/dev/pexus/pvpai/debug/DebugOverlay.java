package dev.pexus.pvpai.debug;

import dev.pexus.pvpai.core.PvpAiEngine;
import dev.pexus.pvpai.world.PlayerSnapshot;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.Vec3d;

import java.util.Locale;

/**
 * Renders controller state without modifying AI decisions.
 */
public final class DebugOverlay {

    private static final int BACKGROUND_COLOR =
            0xB0101820;

    private static final int NORMAL_TEXT_COLOR =
            0xFFE8F5F7;

    private static final int ACTIVE_TEXT_COLOR =
            0xFF66FFAA;

    private static final int DISABLED_TEXT_COLOR =
            0xFFFFCC66;

    private static final int BLOCKED_TEXT_COLOR =
            0xFFFF7777;

    private final PvpAiEngine engine;

    /**
     * Creates the debug overlay.
     *
     * @param engine AI engine to display
     */
    public DebugOverlay(PvpAiEngine engine) {
        this.engine = engine;
    }

    /**
     * Renders the overlay.
     *
     * @param context Minecraft HUD drawing context
     */
    public void render(DrawContext context) {
        if (!engine.overlayEnabled()) {
            return;
        }

        MinecraftClient client =
                MinecraftClient.getInstance();

        if (client.player == null
                || client.world == null) {
            return;
        }

        PlayerSnapshot target = engine.target();

        String targetName =
                target == null
                        ? "none"
                        : target.name();

        double distance =
                target == null
                        ? 0.0
                        : Math.sqrt(
                                target.squaredDistance()
                        );

        String lineOfSight =
                target == null
                        ? "n/a"
                        : target.visible()
                        ? "clear"
                        : "blocked";

        String targetShield =
                target == null
                        ? "n/a"
                        : target.blocking()
                        ? "blocking"
                        : "down";

        Vec3d predicted =
                engine.predictedPosition();

        Vec3d movement =
                engine.movementVector();

        String[] lines = {
                "Langdock PvP AI: " + getStatusText(),
                "State: " + engine.state(),
                "Target: " + targetName,
                format("Distance: %.2f", distance),
                "Line of sight: " + lineOfSight,
                "Target shield: " + targetShield,
                format(
                        "Attack cooldown: %.2f",
                        engine.worldState().attackCooldown()
                ),
                format(
                        "Predicted: %.2f, %.2f, %.2f",
                        predicted.x,
                        predicted.y,
                        predicted.z
                ),
                format(
                        "Movement: %.1f, %.1f, %.1f",
                        movement.x,
                        movement.y,
                        movement.z
                ),
                format(
                        "Tick time: %.3f ms",
                        engine.tickMillis()
                )
        };

        int x = 6;
        int y = 6;
        int width = 238;
        int lineHeight = 11;
        int height = 8 + lines.length * lineHeight;

        context.fill(
                x,
                y,
                x + width,
                y + height,
                BACKGROUND_COLOR
        );

        int textX = x + 6;
        int textY = y + 5;

        for (int index = 0;
             index < lines.length;
             index++) {

            int color = index == 0
                    ? getStatusColor()
                    : NORMAL_TEXT_COLOR;

            context.drawTextWithShadow(
                    client.textRenderer,
                    lines[index],
                    textX,
                    textY,
                    color
            );

            textY += lineHeight;
        }
    }

    /**
     * Returns a short controller status.
     */
    private String getStatusText() {
        if (engine.active()) {
            return "ACTIVE";
        }

        if (engine.enabled()
                && !engine.environmentAllowed()) {
            return "BLOCKED";
        }

        return "OFF";
    }

    /**
     * Returns the color associated with the current status.
     */
    private int getStatusColor() {
        if (engine.active()) {
            return ACTIVE_TEXT_COLOR;
        }

        if (engine.enabled()
                && !engine.environmentAllowed()) {
            return BLOCKED_TEXT_COLOR;
        }

        return DISABLED_TEXT_COLOR;
    }

    /**
     * Formats numeric debug values with a stable locale.
     */
    private String format(
            String pattern,
            Object... arguments
    ) {
        return String.format(
                Locale.ROOT,
                pattern,
                arguments
        );
    }
}