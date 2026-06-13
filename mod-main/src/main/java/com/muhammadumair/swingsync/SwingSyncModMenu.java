package com.muhammadumair.swingsync;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

import com.muhammadumair.swingsync.config.SwingSyncConfigScreen;

/**
 * ModMenu integration for SwingSync.
 * Registers the config screen factory so that users can access
 * SwingSync settings through the in-game Mods button.
 */
public class SwingSyncModMenu implements ModMenuApi {

    /**
     * Provide the config screen factory to ModMenu.
     *
     * @return A factory that creates SwingSync config screens
     */
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return SwingSyncConfigScreen::create;
    }
}
