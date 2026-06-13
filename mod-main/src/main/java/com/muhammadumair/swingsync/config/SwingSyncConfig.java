package com.muhammadumair.swingsync.config;

import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.Config;
import me.shedaniel.autoconfig.annotation.ConfigEntry;
import me.shedaniel.autoconfig.serializer.GsonConfigSerializer;

import net.minecraft.client.gui.screen.Screen;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Cloth Config integration for SwingSync.
 * Uses AutoConfig (JSON-based) with an in-game GUI settings screen.
 *
 * <p>Config is saved to: {@code config/swingsync.json}</p>
 */
@Config(name = "swingsync")
public class SwingSyncConfig implements ConfigData {

    private static final Logger LOGGER = LoggerFactory.getLogger("SwingSync");

    /**
     * Bar position presets — places the cooldown bar in one of 9 screen positions.
     * Each value has a human-readable display name for the config dropdown.
     */
    public enum BarPosition {
        TOP_LEFT("Top Left"),
        TOP_CENTER("Top Center"),
        TOP_RIGHT("Top Right"),
        MID_LEFT("Middle Left"),
        MID_CENTER("Middle Center"),
        MID_RIGHT("Middle Right"),
        BOTTOM_LEFT("Bottom Left"),
        BOTTOM_CENTER("Bottom Center"),
        BOTTOM_RIGHT("Bottom Right");

        private final String displayName;

        BarPosition(String displayName) {
            this.displayName = displayName;
        }

        @Override
        public String toString() {
            return displayName;
        }
    }

    // ===== Config Fields =====

    @ConfigEntry.Gui.Tooltip(count = 1)
    public boolean enabled = true;

    @ConfigEntry.Gui.EnumHandler(option = ConfigEntry.Gui.EnumHandler.EnumDisplayOption.DROPDOWN)
    @ConfigEntry.Gui.Tooltip(count = 1)
    public BarPosition barPosition = BarPosition.BOTTOM_CENTER;

    @ConfigEntry.Gui.Tooltip(count = 1)
    public boolean readyFlash = true;

    @ConfigEntry.Gui.Tooltip(count = 1)
    public boolean showSegments = true;

    /**
     * Default constructor. Required by Cloth Config AutoConfig for instantiation.
     */
    public SwingSyncConfig() {
    }

    /**
     * Initialize the config system. Must be called once during mod initialization.
     * Registers the Cloth Config serializer and loads config from disk.
     */
    public static void init() {
        AutoConfig.register(SwingSyncConfig.class, GsonConfigSerializer::new);
    }

    /**
     * Get the current config instance from AutoConfig.
     *
     * @return the current config data
     */
    public static SwingSyncConfig get() {
        return AutoConfig.getConfigHolder(SwingSyncConfig.class).getConfig();
    }

    /**
     * Check if the mod is enabled.
     */
    public static boolean isEnabled() {
        try {
            return get().enabled;
        } catch (Exception e) {
            LOGGER.warn("Failed to read config 'enabled', using default: true", e);
            return true;
        }
    }

    /**
     * Get the bar position preset.
     */
    public static BarPosition getBarPosition() {
        try {
            return get().barPosition;
        } catch (Exception e) {
            LOGGER.warn("Failed to read config 'barPosition', using default: BOTTOM_CENTER", e);
            return BarPosition.BOTTOM_CENTER;
        }
    }

    /**
     * Check if the ready flash is enabled.
     */
    public static boolean isReadyFlashEnabled() {
        try {
            return get().readyFlash;
        } catch (Exception e) {
            LOGGER.warn("Failed to read config 'readyFlash', using default: true", e);
            return true;
        }
    }

    /**
     * Check if segments should be shown.
     */
    public static boolean shouldShowSegments() {
        try {
            return get().showSegments;
        } catch (Exception e) {
            LOGGER.warn("Failed to read config 'showSegments', using default: true", e);
            return true;
        }
    }

    /**
     * Build and return the config screen for the given parent screen.
     */
    public static Screen createScreen(Screen parent) {
        return AutoConfig.getConfigScreen(SwingSyncConfig.class, parent).get();
    }
}
