package com.coreclient.titlescreen;

/**
 * Stores the active theme across all screens.
 *
 * Four modes:
 *   DARK          — animated pixel-art night jungle
 *   LIGHT         — animated pixel-art day landscape
 *   REALISM_DARK  — blurred portal/jungle screenshot
 *   REALISM_LIGHT — blurred river-valley screenshot
 *
 * Two toggle buttons on the title screen:
 *   Top-right  ☀ Light / ☾ Dark   → toggleDarkLight()
 *   Top-left   🌄 Realism          → toggleRealism()
 */
public class ThemeConfig {
    public enum Theme { DARK, LIGHT, REALISM_DARK, REALISM_LIGHT }

    private static Theme current = Theme.DARK;

    public static Theme   get()    { return current; }
    public static void    set(Theme t) { current = t; }
    public static boolean isDark() { return current == Theme.DARK || current == Theme.REALISM_DARK; }
    public static boolean isRealism() { return current == Theme.REALISM_DARK || current == Theme.REALISM_LIGHT; }

    /**
     * Toggles between dark and light, preserving the realism flag.
     * DARK ↔ LIGHT   /   REALISM_DARK ↔ REALISM_LIGHT
     */
    public static void toggleDarkLight() {
        current = switch (current) {
            case DARK          -> Theme.LIGHT;
            case LIGHT         -> Theme.DARK;
            case REALISM_DARK  -> Theme.REALISM_LIGHT;
            case REALISM_LIGHT -> Theme.REALISM_DARK;
        };
    }

    /**
     * Toggles realism on/off, preserving dark/light.
     * DARK ↔ REALISM_DARK   /   LIGHT ↔ REALISM_LIGHT
     */
    public static void toggleRealism() {
        current = switch (current) {
            case DARK          -> Theme.REALISM_DARK;
            case REALISM_DARK  -> Theme.DARK;
            case LIGHT         -> Theme.REALISM_LIGHT;
            case REALISM_LIGHT -> Theme.LIGHT;
        };
    }

    /** Label for the dark/light toggle button (top-right) */
    public static String darkLightLabel() {
        return isDark() ? "\u2600 Light" : "\u263D Dark";
    }

    /** Label for the realism toggle button (top-left). Glows when active. */
    public static String realismLabel() {
        return isRealism() ? "\uD83C\uDF04 Realism ON" : "\uD83C\uDF04 Realism";
    }
}
