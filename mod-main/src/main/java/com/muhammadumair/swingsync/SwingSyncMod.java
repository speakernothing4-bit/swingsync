package com.muhammadumair.swingsync;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Main mod initializer for SwingSync.
 * Handles mod-level initialization and logging setup.
 */
public class SwingSyncMod {
    public static final String MOD_ID = "swingsync";
    public static final String MOD_NAME = "SwingSync";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_NAME);

    /**
     * Called on mod initialization.
     */
    public static void init() {
        LOGGER.info("SwingSync mod initialized!");
    }
}
