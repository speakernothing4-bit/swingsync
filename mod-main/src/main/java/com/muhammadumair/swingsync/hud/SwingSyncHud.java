package com.muhammadumair.swingsync.hud;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.player.PlayerEntity;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.muhammadumair.swingsync.config.SwingSyncConfig;
import com.muhammadumair.swingsync.config.SwingSyncConfig.BarPosition;

/**
 * HUD renderer for the SwingSync attack cooldown bar.
 * Handles all rendering logic including the bar, segments, and flash effects.
 */
public class SwingSyncHud {
    private static final Logger LOGGER = LoggerFactory.getLogger("SwingSync");

    // ===== Color Constants (ARGB Format) =====
    private static final int COLOR_RED = 0xFFFF4444;
    private static final int COLOR_YELLOW = 0xFFFFD700;
    private static final int COLOR_GREEN = 0xFF44FF88;
    private static final int COLOR_BACKGROUND = 0x5A000000;
    private static final int COLOR_FLASH = 0xFF44FF88;

    // ===== Bar Size (hardcoded — removed from config) =====
    private static final int BAR_WIDTH = 100;
    private static final int BAR_HEIGHT = 8;

    // ===== Rendering Constants =====
    private static final int SEGMENT_COUNT = 10;
    private static final int SEGMENT_GAP = 1;
    private static final int PADDING = 2;
    private static final int EDGE_MARGIN = 10;

    // ===== Flash Constants (bigger and longer) =====
    private static final int FLASH_DURATION = 20;
    private static final int FLASH_THICKNESS = 6;

    // ===== Instance Fields =====
    private int flashFramesRemaining = 0;
    private boolean wasFullyCharged = false;
    private boolean hasRendered = false;

    /**
     * Render the attack cooldown HUD element.
     *
     * @param drawContext The DrawContext used for rendering
     * @param tickCounter The render tick counter for partial ticks
     */
    public void render(DrawContext drawContext, RenderTickCounter tickCounter) {
        try {
            if (!SwingSyncConfig.isEnabled()) {
                return;
            }

            MinecraftClient client = MinecraftClient.getInstance();
            PlayerEntity player = client.player;

            if (player == null) {
                return;
            }

            float cooldownProgress = player.getAttackCooldownProgress(1.0f);

            int screenWidth = client.getWindow().getScaledWidth();
            int screenHeight = client.getWindow().getScaledHeight();

            BarPosition position = SwingSyncConfig.getBarPosition();
            int[] coords = calculatePosition(position, screenWidth, screenHeight);
            int x = coords[0];
            int y = coords[1];

            // Draw background
            drawBackground(drawContext, x, y, BAR_WIDTH, BAR_HEIGHT);

            // Draw bar or segments
            if (SwingSyncConfig.shouldShowSegments()) {
                drawSegmentedBar(drawContext, x, y, BAR_WIDTH, BAR_HEIGHT, cooldownProgress);
            } else {
                drawSolidBar(drawContext, x, y, BAR_WIDTH, BAR_HEIGHT, cooldownProgress);
            }

            // Handle ready flash — only trigger once per cooldown cycle
            boolean isFullyCharged = cooldownProgress >= 1.0f;
            if (isFullyCharged && !wasFullyCharged) {
                if (SwingSyncConfig.isReadyFlashEnabled()) {
                    flashFramesRemaining = FLASH_DURATION;
                }
            }
            wasFullyCharged = isFullyCharged;

            // Draw flash effect if active
            if (flashFramesRemaining > 0) {
                drawFlash(drawContext, screenWidth, screenHeight);
                flashFramesRemaining--;
            }

            // Log first successful render for debugging
            if (!hasRendered) {
                hasRendered = true;
                LOGGER.info("SwingSync HUD rendered! cooldown={} position={}", cooldownProgress, position);
            }
        } catch (Exception e) {
            LOGGER.error("Unexpected error in SwingSync HUD render: {}", e.getMessage(), e);
        }
    }

    /**
     * Calculate bar X,Y coordinates based on the preset position.
     *
     * @param position     The bar position preset
     * @param screenWidth  Screen width in pixels
     * @param screenHeight Screen height in pixels
     * @return int array [x, y]
     */
    private int[] calculatePosition(BarPosition position, int screenWidth, int screenHeight) {
        int x, y;
        switch (position) {
            case TOP_LEFT:
                x = EDGE_MARGIN;
                y = EDGE_MARGIN;
                break;
            case TOP_CENTER:
                x = (screenWidth - BAR_WIDTH) / 2;
                y = EDGE_MARGIN;
                break;
            case TOP_RIGHT:
                x = screenWidth - BAR_WIDTH - EDGE_MARGIN;
                y = EDGE_MARGIN;
                break;
            case MID_LEFT:
                x = EDGE_MARGIN;
                y = (screenHeight - BAR_HEIGHT) / 2;
                break;
            case MID_CENTER:
                x = (screenWidth - BAR_WIDTH) / 2;
                y = (screenHeight - BAR_HEIGHT) / 2;
                break;
            case MID_RIGHT:
                x = screenWidth - BAR_WIDTH - EDGE_MARGIN;
                y = (screenHeight - BAR_HEIGHT) / 2;
                break;
            case BOTTOM_LEFT:
                x = EDGE_MARGIN;
                y = screenHeight - BAR_HEIGHT - 60;
                break;
            case BOTTOM_CENTER:
                x = (screenWidth - BAR_WIDTH) / 2;
                y = screenHeight - BAR_HEIGHT - 60;
                break;
            case BOTTOM_RIGHT:
                x = screenWidth - BAR_WIDTH - EDGE_MARGIN;
                y = screenHeight - BAR_HEIGHT - 60;
                break;
            default:
                x = (screenWidth - BAR_WIDTH) / 2;
                y = screenHeight - BAR_HEIGHT - 60;
                break;
        }
        return new int[]{x, y};
    }

    /**
     * Draw the background rectangle behind the bar.
     */
    private void drawBackground(DrawContext drawContext, int x, int y, int width, int height) {
        drawContext.fill(
            x - PADDING,
            y - PADDING,
            x + width + PADDING,
            y + height + PADDING,
            COLOR_BACKGROUND
        );
    }

    /**
     * Draw the bar as 10 equal segments separated by gaps.
     */
    private void drawSegmentedBar(DrawContext drawContext, int x, int y, int width, int height,
            float cooldownProgress) {
        int segmentWidth = (width - (SEGMENT_COUNT - 1) * SEGMENT_GAP) / SEGMENT_COUNT;
        int filledSegments = Math.round(cooldownProgress * SEGMENT_COUNT);

        for (int i = 0; i < SEGMENT_COUNT; i++) {
            int segmentX = x + i * (segmentWidth + SEGMENT_GAP);
            int color = getColorForProgress(cooldownProgress);

            if (i < filledSegments) {
                drawContext.fill(segmentX, y, segmentX + segmentWidth, y + height, color);
            }
        }
    }

    /**
     * Draw the bar as one solid rectangle.
     */
    private void drawSolidBar(DrawContext drawContext, int x, int y, int width, int height,
            float cooldownProgress) {
        int filledWidth = Math.round(width * cooldownProgress);
        int color = getColorForProgress(cooldownProgress);
        drawContext.fill(x, y, x + filledWidth, y + height, color);
    }

    /**
     * Get the color based on cooldown progress.
     *
     * @param progress Cooldown progress from 0.0 to 1.0
     * @return ARGB color value
     */
    private int getColorForProgress(float progress) {
        if (progress < 0.5f) {
            return COLOR_RED;
        } else if (progress < 0.8f) {
            return COLOR_YELLOW;
        } else {
            return COLOR_GREEN;
        }
    }

    /**
     * Draw the screen-edge flash effect.
     */
    private void drawFlash(DrawContext drawContext, int screenWidth, int screenHeight) {
        // Fade alpha based on remaining frames
        float fadeAlpha = (float) flashFramesRemaining / FLASH_DURATION;
        int alpha = Math.round(255 * fadeAlpha);
        int flashColor = (alpha << 24) | (COLOR_FLASH & 0x00FFFFFF);

        // Top edge
        drawContext.fill(0, 0, screenWidth, FLASH_THICKNESS, flashColor);

        // Bottom edge
        drawContext.fill(0, screenHeight - FLASH_THICKNESS, screenWidth, screenHeight, flashColor);

        // Left edge
        drawContext.fill(0, 0, FLASH_THICKNESS, screenHeight, flashColor);

        // Right edge
        drawContext.fill(screenWidth - FLASH_THICKNESS, 0, screenWidth, screenHeight, flashColor);
    }
}
