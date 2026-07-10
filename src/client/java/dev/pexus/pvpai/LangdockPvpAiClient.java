package dev.pexus.pvpai;

import dev.pexus.pvpai.config.ConfigManager;
import dev.pexus.pvpai.config.ModConfig;
import dev.pexus.pvpai.core.PvpAiEngine;
import dev.pexus.pvpai.debug.DebugOverlay;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Fabric client entry point for Langdock PvP AI Lab.
 */
public final class LangdockPvpAiClient
        implements ClientModInitializer {

    public static final String MOD_ID =
            "langdock_pvp_ai";

    public static final Logger LOGGER =
            LoggerFactory.getLogger(MOD_ID);

    /**
     * Registers configuration, controls, tick events and HUD rendering.
     */
    @Override
    public void onInitializeClient() {
        ModConfig config = ConfigManager.load();

        PvpAiEngine engine =
                new PvpAiEngine(config);

        DebugOverlay debugOverlay =
                new DebugOverlay(engine);

        KeyBinding.Category category =
                KeyBinding.Category.create(
                        Identifier.of(
                                MOD_ID,
                                "controls"
                        )
                );

        KeyBinding toggleAiKey =
                KeyBindingHelper.registerKeyBinding(
                        new KeyBinding(
                                "key.langdock_pvp_ai.toggle",
                                InputUtil.Type.KEYSYM,
                                GLFW.GLFW_KEY_P,
                                category
                        )
                );

        KeyBinding toggleOverlayKey =
                KeyBindingHelper.registerKeyBinding(
                        new KeyBinding(
                                "key.langdock_pvp_ai.overlay",
                                InputUtil.Type.KEYSYM,
                                GLFW.GLFW_KEY_O,
                                category
                        )
                );

        ClientTickEvents.END_CLIENT_TICK.register(
                client -> {
                    while (toggleAiKey.wasPressed()) {
                        engine.toggle(client);
                    }

                    while (toggleOverlayKey.wasPressed()) {
                        boolean showOverlay =
                                !engine.overlayEnabled();

                        engine.setOverlayEnabled(
                                showOverlay
                        );

                        if (client.player != null) {
                            client.player.sendMessage(
                                    Text.literal(
                                            "PvP AI overlay "
                                                    + (
                                                    showOverlay
                                                            ? "shown"
                                                            : "hidden"
                                            )
                                    ),
                                    true
                            );
                        }
                    }

                    engine.tick(client);
                }
        );

        HudElementRegistry.addLast(
                Identifier.of(
                        MOD_ID,
                        "debug_overlay"
                ),
                (context, tickCounter) ->
                        debugOverlay.render(context)
        );

        LOGGER.info(
                "Langdock PvP AI Lab initialized. "
                        + "Automation defaults to {}.",
                config.enabledByDefault
                        ? "enabled"
                        : "disabled"
        );
    }
}