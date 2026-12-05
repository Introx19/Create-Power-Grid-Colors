package dev.yarik.powergridcolors.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import dev.yarik.powergridcolors.ColorProperties;
import dev.yarik.powergridcolors.ComponentColor;
import dev.yarik.powergridcolors.ITraceColorLayer;
import dev.yarik.powergridcolors.PowergridColors;
import dev.yarik.powergridcolors.TraceColorHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraftforge.fml.loading.FMLPaths;
import org.patryk3211.powergrid.circuits.components.ComponentRegistry;
import org.patryk3211.powergrid.circuits.schematic.CircuitLayer;
import org.patryk3211.powergrid.circuits.schematic.CircuitSchematic;
import org.patryk3211.powergrid.circuits.schematic.PlacedComponent;

import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Client-side local cache for trace colors and component colors when connected to a server
 * that does not have {@code powergrid_colors} installed.
 */
public final class LocalColorCache {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Type CACHE_MAP_TYPE = new TypeToken<Map<String, CacheEntry>>() {}.getType();
    private static final Path CACHE_FILE = FMLPaths.CONFIGDIR.get().resolve("powergrid_colors_cache.json");

    private static final Map<String, CacheEntry> ENTRIES = new HashMap<>();
    private static boolean loaded = false;

    private LocalColorCache() {}

    public static synchronized void saveFrom(CircuitSchematic schematic) {
        saveFrom(schematic, null, null);
    }

    public static synchronized void saveFrom(CircuitSchematic schematic, Level level, BlockPos pos) {
        if (schematic == null) return;
        ensureLoaded();

        String key = computeFingerprint(schematic);
        String locKey = locationKey(level, pos);
        if (key == null && locKey == null) return;

        CircuitLayer front = schematic.front();
        CircuitLayer back = schematic.back();
        byte[] frontColors = front != null ? ((ITraceColorLayer) front).powergridColors$getColors() : null;
        byte[] backColors = back != null ? ((ITraceColorLayer) back).powergridColors$getColors() : null;

        boolean hasFront = TraceColorHelper.hasNonZero(frontColors);
        boolean hasBack = TraceColorHelper.hasNonZero(backColors);

        Map<String, ComponentColors> compColors = new HashMap<>();
        for (PlacedComponent placed : schematic.components()) {
            ComponentColor outline = placed.has(ColorProperties.OUTLINE_COLOR)
                    ? placed.get(ColorProperties.OUTLINE_COLOR)
                    : ComponentColor.DEFAULT;
            ComponentColor terminal = placed.has(ColorProperties.TERMINAL_COLOR)
                    ? placed.get(ColorProperties.TERMINAL_COLOR)
                    : ComponentColor.DEFAULT;

            if ((outline != null && !outline.isDefault()) || (terminal != null && !terminal.isDefault())) {
                ComponentColors cc = new ComponentColors();
                cc.outline = outline != null ? outline.name() : ComponentColor.DEFAULT.name();
                cc.terminal = terminal != null ? terminal.name() : ComponentColor.DEFAULT.name();
                compColors.put(componentKey(placed), cc);
                compColors.putIfAbsent(fallbackPosKey(placed), cc);
            }
        }

        if (!hasFront && !hasBack && compColors.isEmpty()) {
            boolean removed = key != null && ENTRIES.remove(key) != null;
            if (locKey != null && ENTRIES.remove(locKey) != null) {
                removed = true;
            }
            if (removed) {
                persist();
            }
            return;
        }

        CacheEntry entry = new CacheEntry();
        if (hasFront) {
            entry.front = Base64.getEncoder().encodeToString(frontColors);
        }
        if (hasBack) {
            entry.back = Base64.getEncoder().encodeToString(backColors);
        }
        if (!compColors.isEmpty()) {
            entry.components = compColors;
        }

        if (key != null) {
            ENTRIES.put(key, entry);
        }
        if (locKey != null) {
            ENTRIES.put(locKey, entry);
        }
        persist();
    }

    public static synchronized void applyTo(CircuitSchematic schematic) {
        applyTo(schematic, null, null);
    }

    public static synchronized boolean applyTo(CircuitSchematic schematic, Level level, BlockPos pos) {
        if (schematic == null) return false;
        ensureLoaded();

        String key = computeFingerprint(schematic);
        CacheEntry entry = key != null ? ENTRIES.get(key) : null;
        boolean fromLocationFallback = false;
        if (entry == null) {
            String locKey = locationKey(level, pos);
            if (locKey != null) {
                entry = ENTRIES.get(locKey);
                fromLocationFallback = entry != null;
            }
        }
        if (entry == null) return false;

        CircuitLayer front = schematic.front();
        if (front != null && entry.front != null) {
            try {
                byte[] decoded = Base64.getDecoder().decode(entry.front);
                if (decoded.length == 256) {
                    applyLayerColors(front, decoded, fromLocationFallback);
                }
            } catch (IllegalArgumentException ignored) {
            }
        }

        CircuitLayer back = schematic.back();
        if (back != null && entry.back != null) {
            try {
                byte[] decoded = Base64.getDecoder().decode(entry.back);
                if (decoded.length == 256) {
                    applyLayerColors(back, decoded, fromLocationFallback);
                }
            } catch (IllegalArgumentException ignored) {
            }
        }

        if (entry.components != null && !entry.components.isEmpty()) {
            for (PlacedComponent placed : schematic.components()) {
                ComponentColors cc = entry.components.get(componentKey(placed));
                if (cc == null) {
                    cc = entry.components.get(fallbackPosKey(placed));
                }
                if (cc == null) continue;

                if (cc.outline != null && placed.has(ColorProperties.OUTLINE_COLOR)) {
                    ComponentColor parsed = parseColor(cc.outline);
                    if (parsed != null) {
                        placed.set(ColorProperties.OUTLINE_COLOR, parsed);
                    }
                }
                if (cc.terminal != null && placed.has(ColorProperties.TERMINAL_COLOR)) {
                    ComponentColor parsed = parseColor(cc.terminal);
                    if (parsed != null) {
                        placed.set(ColorProperties.TERMINAL_COLOR, parsed);
                    }
                }
            }
        }
        return true;
    }

    private static void applyLayerColors(CircuitLayer layer, byte[] decoded, boolean filterByTrace) {
        ITraceColorLayer colorLayer = (ITraceColorLayer) layer;
        if (!filterByTrace) {
            colorLayer.powergridColors$setColors(decoded);
            return;
        }
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                byte c = decoded[y * 16 + x];
                if (c != 0 && layer.hasTrace(x, y)) {
                    colorLayer.powergridColors$setColor(x, y, c);
                }
            }
        }
    }

    private static String locationKey(Level level, BlockPos pos) {
        if (level == null || pos == null) return null;
        ServerData serverData = Minecraft.getInstance().getCurrentServer();
        String serverId = serverData != null && serverData.ip != null ? serverData.ip : "local";
        return "loc:" + serverId + ":" + level.dimension().location() + ":" + pos.getX() + "," + pos.getY() + "," + pos.getZ();
    }

    private static ComponentColor parseColor(String name) {
        try {
            return ComponentColor.valueOf(name);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private static String componentKey(PlacedComponent placed) {
        ResourceLocation id = placed.component != null ? ComponentRegistry.getId(placed.component) : null;
        if (id != null) {
            return placed.x + ":" + placed.y + ":" + id;
        }
        return fallbackPosKey(placed);
    }

    private static String fallbackPosKey(PlacedComponent placed) {
        return placed.x + "," + placed.y;
    }

    /**
     * Computes a deterministic structural fingerprint from trace occupancy and placed component
     * coordinates/IDs so the key survives a round-trip through a vanilla PowerGrid server.
     */
    private static String computeFingerprint(CircuitSchematic schematic) {
        boolean anyContent = !schematic.components().isEmpty();
        byte[] frontBits = new byte[32];
        byte[] backBits = new byte[32];

        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                int idx = y * 16 + x;
                if (schematic.hasTrace(CircuitSchematic.Layer.FRONT, x, y)) {
                    frontBits[idx >> 3] |= (byte) (1 << (idx & 7));
                    anyContent = true;
                }
                if (schematic.hasTrace(CircuitSchematic.Layer.BACK, x, y)) {
                    backBits[idx >> 3] |= (byte) (1 << (idx & 7));
                    anyContent = true;
                }
            }
        }

        if (!anyContent) {
            return null;
        }

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            digest.update(frontBits);
            digest.update(backBits);

            List<PlacedComponent> sorted = new ArrayList<>(schematic.components());
            sorted.sort(Comparator.comparingInt((PlacedComponent c) -> c.x)
                    .thenComparingInt(c -> c.y)
                    .thenComparing(LocalColorCache::componentKey));

            for (PlacedComponent c : sorted) {
                String desc = componentKey(c) + ";";
                digest.update(desc.getBytes(StandardCharsets.UTF_8));
            }

            byte[] hash = digest.digest();
            StringBuilder hex = new StringBuilder(hash.length * 2);
            for (byte b : hash) {
                hex.append(Character.forDigit((b >> 4) & 0xF, 16));
                hex.append(Character.forDigit(b & 0xF, 16));
            }
            return hex.toString();
        } catch (Exception e) {
            PowergridColors.LOGGER.error("[PowerGrid Colors] Failed to compute schematic fingerprint", e);
            return null;
        }
    }

    private static void ensureLoaded() {
        if (loaded) return;
        loaded = true;
        if (!Files.exists(CACHE_FILE)) return;

        try (Reader reader = Files.newBufferedReader(CACHE_FILE, StandardCharsets.UTF_8)) {
            Map<String, CacheEntry> parsed = GSON.fromJson(reader, CACHE_MAP_TYPE);
            if (parsed != null) {
                ENTRIES.putAll(parsed);
            }
        } catch (Exception e) {
            PowergridColors.LOGGER.warn("[PowerGrid Colors] Failed to load local color cache from {}", CACHE_FILE, e);
        }
    }

    private static void persist() {
        try {
            Files.createDirectories(CACHE_FILE.getParent());
            try (Writer writer = Files.newBufferedWriter(CACHE_FILE, StandardCharsets.UTF_8)) {
                GSON.toJson(ENTRIES, CACHE_MAP_TYPE, writer);
            }
        } catch (Exception e) {
            PowergridColors.LOGGER.warn("[PowerGrid Colors] Failed to save local color cache to {}", CACHE_FILE, e);
        }
    }

    private static final class CacheEntry {
        String front;
        String back;
        Map<String, ComponentColors> components;
    }

    private static final class ComponentColors {
        String outline;
        String terminal;
    }
}
