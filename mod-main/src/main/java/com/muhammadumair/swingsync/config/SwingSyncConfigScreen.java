package com.muhammadumair.swingsync.config;

import net.minecraft.client.gui.screen.Screen;

/**
 * Factory for creating the SwingSync config screen.
 * Used by ModMenu to display config options in the in-game Mods screen.
 */
public class SwingSyncConfigScreen {

    /**
     * Create the config screen for SwingSync.
     *
     * @param parent The parent screen to return to when closed
     * @return A new config screen instance
     */
    public static Screen create(Screen parent) {
        return SwingSyncConfig.createScreen(parent);
    }
}
