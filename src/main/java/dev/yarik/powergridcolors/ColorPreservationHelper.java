package dev.yarik.powergridcolors;

import net.minecraft.nbt.CompoundTag;
import org.patryk3211.powergrid.circuits.schematic.CircuitLayer;
import org.patryk3211.powergrid.circuits.schematic.CircuitSchematic;
import org.patryk3211.powergrid.circuits.schematic.PlacedComponent;

import java.util.HashMap;
import java.util.Map;

/**
 * Preserves existing trace and component colors on the server when a schematic is updated
 * by a client that does not have {@code powergrid_colors} installed.
 */
public final class ColorPreservationHelper {
    public static final String PRESENT_TAG = "PowergridColorsPresent";

    private ColorPreservationHelper() {}

    public static boolean hasAnyColorData(CompoundTag tag) {
        if (tag == null) return false;
        return tag.contains(PRESENT_TAG)
                || tag.contains("FrontTraceColors")
                || tag.contains("BackTraceColors");
    }

    public static Snapshot takeSnapshot(CircuitSchematic schematic) {
        if (schematic == null) return null;

        byte[] frontCopy = null;
        CircuitLayer front = schematic.front();
        if (front != null) {
            byte[] src = ((ITraceColorLayer) front).powergridColors$getColors();
            if (TraceColorHelper.hasNonZero(src)) {
                frontCopy = new byte[256];
                System.arraycopy(src, 0, frontCopy, 0, 256);
            }
        }

        byte[] backCopy = null;
        CircuitLayer back = schematic.back();
        if (back != null) {
            byte[] src = ((ITraceColorLayer) back).powergridColors$getColors();
            if (TraceColorHelper.hasNonZero(src)) {
                backCopy = new byte[256];
                System.arraycopy(src, 0, backCopy, 0, 256);
            }
        }

        Map<String, ComponentColors> compColors = new HashMap<>();
        for (PlacedComponent placed : schematic.components()) {
            ComponentColor outline = placed.has(ColorProperties.OUTLINE_COLOR)
                    ? placed.get(ColorProperties.OUTLINE_COLOR)
                    : ComponentColor.DEFAULT;
            ComponentColor terminal = placed.has(ColorProperties.TERMINAL_COLOR)
                    ? placed.get(ColorProperties.TERMINAL_COLOR)
                    : ComponentColor.DEFAULT;
            if ((outline != null && !outline.isDefault()) || (terminal != null && !terminal.isDefault())) {
                ComponentColors cc = new ComponentColors(
                        outline != null ? outline : ComponentColor.DEFAULT,
                        terminal != null ? terminal : ComponentColor.DEFAULT
                );
                if (placed.uuid != null) {
                    compColors.put(placed.uuid.toString(), cc);
                }
                compColors.putIfAbsent(placed.x + "," + placed.y, cc);
            }
        }

        if (frontCopy == null && backCopy == null && compColors.isEmpty()) {
            return null;
        }
        return new Snapshot(frontCopy, backCopy, compColors);
    }

    public static void restoreColors(CircuitSchematic target, Snapshot snapshot) {
        if (target == null || snapshot == null) return;

        if (snapshot.frontColors != null && target.front() != null) {
            applyLayerFiltered(target.front(), snapshot.frontColors);
        }
        if (snapshot.backColors != null && target.back() != null) {
            applyLayerFiltered(target.back(), snapshot.backColors);
        }

        if (!snapshot.components.isEmpty()) {
            for (PlacedComponent placed : target.components()) {
                ComponentColors cc = placed.uuid != null ? snapshot.components.get(placed.uuid.toString()) : null;
                if (cc == null) {
                    cc = snapshot.components.get(placed.x + "," + placed.y);
                }
                if (cc == null) continue;

                if (cc.outline != null && !cc.outline.isDefault() && placed.has(ColorProperties.OUTLINE_COLOR)) {
                    placed.set(ColorProperties.OUTLINE_COLOR, cc.outline);
                }
                if (cc.terminal != null && !cc.terminal.isDefault() && placed.has(ColorProperties.TERMINAL_COLOR)) {
                    placed.set(ColorProperties.TERMINAL_COLOR, cc.terminal);
                }
            }
        }
    }

    private static void applyLayerFiltered(CircuitLayer layer, byte[] saved) {
        ITraceColorLayer colorLayer = (ITraceColorLayer) layer;
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                byte c = saved[y * 16 + x];
                if (c != 0 && layer.hasTrace(x, y)) {
                    colorLayer.powergridColors$setColor(x, y, c);
                }
            }
        }
    }

    public static final class Snapshot {
        final byte[] frontColors;
        final byte[] backColors;
        final Map<String, ComponentColors> components;

        Snapshot(byte[] frontColors, byte[] backColors, Map<String, ComponentColors> components) {
            this.frontColors = frontColors;
            this.backColors = backColors;
            this.components = components;
        }
    }

    private static final class ComponentColors {
        final ComponentColor outline;
        final ComponentColor terminal;

        ComponentColors(ComponentColor outline, ComponentColor terminal) {
            this.outline = outline;
            this.terminal = terminal;
        }
    }
}
