package com.muhammadumair.swingsync;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.muhammadumair.swingsync.config.SwingSyncConfig;
import com.muhammadumair.swingsync.hud.SwingSyncHud;

/**
 * Client entrypoint for SwingSync.
 * Registers the HUD element, keybind, and initializes client-side logic.
 */
public class SwingSyncClient implements ClientModInitializer {
    private static final Logger LOGGER = LoggerFactory.getLogger("SwingSync");
    private static KeyBinding openConfigKey;

    @Override
    public void onInitializeClient() {
        LOGGER.info("Initializing SwingSync client...");

        // Load configuration
        try {
            SwingSyncConfig.init();
            LOGGER.info("SwingSync config loaded successfully.");
        } catch (Exception e) {
            LOGGER.error("Failed to initialize SwingSync config: {}", e.getMessage(), e);
        }

        // Register keybind (J key to open config screen)
        openConfigKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.swingsync.open_config",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_J,
            new KeyBinding.Category(Identifier.of("swingsync", "keycategory"))
        ));
        LOGGER.info("SwingSync keybind registered (J key).");

        // Handle keybind press each tick
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;
            while (openConfigKey.wasPressed()) {
                try {
                    client.setScreen(SwingSyncConfig.createScreen(client.currentScreen));
                    LOGGER.info("SwingSync config screen opened via keybind.");
                } catch (Exception e) {
                    LOGGER.error("Failed to open SwingSync config screen: {}", e.getMessage(), e);
                }
            }
        });

        // Create HUD instance
        SwingSyncHud hud = new SwingSyncHud();

        // Register HUD element with HudElementRegistry
        try {
            HudElementRegistry.addLast(
                Identifier.of(SwingSyncMod.MOD_ID, "cooldown_bar"),
                (DrawContext drawContext, RenderTickCounter tickCounter) -> {
                    try {
                        hud.render(drawContext, tickCounter);
                    } catch (Exception e) {
                        LOGGER.error("Error rendering SwingSync HUD: {}", e.getMessage(), e);
                    }
                }
            );
            LOGGER.info("SwingSync HUD element registered successfully.");
        } catch (Exception e) {
            LOGGER.error("Failed to register SwingSync HUD element: {}", e.getMessage(), e);
        }

        LOGGER.info("SwingSync client initialized!");
    }
}
