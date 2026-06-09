package com.coreclient.titlescreen.hud;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public class HudConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("core-hud.json");

    private static Map<String, Object> states = new HashMap<>();

    // ── Booleans ─────────────────────────────────────────────────────────────
    public static boolean getBool(String id, boolean def) {
        Object v = states.get(id);
        if (v instanceof Boolean) return (Boolean) v;
        return def;
    }
    /** Legacy compat */
    public static boolean get(String id, boolean def) { return getBool(id, def); }
    public static void set(String id, boolean v) { states.put(id, v); }

    // ── Integers (colours, sizes, positions) ─────────────────────────────────
    public static int getInt(String id, int def) {
        Object v = states.get(id);
        if (v instanceof Number) return ((Number) v).intValue();
        return def;
    }
    public static void set(String id, int v)     { states.put(id, v); }

    // ── Floats ───────────────────────────────────────────────────────────────
    public static float getFloat(String id, float def) {
        Object v = states.get(id);
        if (v instanceof Number) return ((Number) v).floatValue();
        return def;
    }
    public static void set(String id, float v) { states.put(id, (double) v); }

    // ── Strings ──────────────────────────────────────────────────────────────
    public static String getString(String id, String def) {
        Object v = states.get(id);
        if (v instanceof String) return (String) v;
        return def;
    }
    public static void set(String id, String v) { states.put(id, v); }

    // ── Persistence ──────────────────────────────────────────────────────────
    public static void load() {
        if (!Files.exists(FILE)) return;
        try (Reader r = Files.newBufferedReader(FILE)) {
            @SuppressWarnings("unchecked")
            Map<String, Object> loaded = GSON.fromJson(r, Map.class);
            if (loaded != null) states = loaded;
        } catch (Exception ignored) {}
    }

    public static void save() {
        try (Writer w = Files.newBufferedWriter(FILE)) {
            GSON.toJson(states, w);
        } catch (Exception ignored) {}
    }
}
