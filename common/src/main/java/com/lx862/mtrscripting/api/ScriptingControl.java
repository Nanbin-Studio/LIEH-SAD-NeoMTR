package com.lx862.mtrscripting.api;

import com.lx862.mtrscripting.ScriptManager;

/**
 * Mod-wide master switch for executing JavaScript shipped by resource packs.
 *
 * <p>Resource pack scripts are evaluated with Rhino and can call into Java. Even with the class
 * shutter installed there is always a residual risk when running code written by someone else, so
 * scripts start <b>disabled</b> and the player has to opt in. Every place that evaluates resource pack
 * JavaScript (the JCM PIDS presets and the NTE train / eye candy scripts) has to consult this class,
 * so a single switch covers the whole mod and nothing is silently executed before the switch is on.</p>
 */
public final class ScriptingControl {
    private static volatile boolean enabled = false;
    private static volatile boolean loggedDisabled = false;

    private ScriptingControl() {
    }

    /**
     * @return Whether resource pack JavaScript may currently be loaded and executed.
     */
    public static boolean isEnabled() {
        return enabled;
    }

    public static void setEnabled(boolean enabled) {
        ScriptingControl.enabled = enabled;
    }

    /**
     * Check the switch before loading scripts, logging once why they are skipped.
     *
     * @param context Human readable name of the script context that is about to be loaded
     * @return Whether the caller may evaluate its scripts
     */
    public static boolean canLoadScripts(String context) {
        if (enabled) return true;
        if (!loggedDisabled) {
            loggedDisabled = true;
            ScriptManager.LOGGER.info(
                    "[Scripting] JavaScript from resource packs is disabled, skipping {} scripts. " +
                    "Enable \"JavaScript scripts\" in the client config to load them.",
                    context
            );
        }
        return false;
    }
}
