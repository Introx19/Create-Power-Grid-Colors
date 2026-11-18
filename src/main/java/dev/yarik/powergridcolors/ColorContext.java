package dev.yarik.powergridcolors;

import org.patryk3211.powergrid.circuits.components.ConnectorComponent;
import org.patryk3211.powergrid.circuits.schematic.PlacedComponent;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Carries the component currently being drawn into the constant-replacing hooks.
 * Set by the render call sites around the footprint draw. Render thread only.
 *
 * Diagnostics: the first few events of each kind are logged, so the log shows
 * which draw path ran, whether a component was in context, and whether a colour was applied.
 */
public final class ColorContext {
    private static final boolean DIAGNOSTICS = false;
    private static final int LOG_LIMIT = 6;

    private static final ThreadLocal<PlacedComponent> CURRENT = new ThreadLocal<>();
    private static final ThreadLocal<String> SOURCE = new ThreadLocal<>();

    private static final AtomicInteger WRAP_LOGS = new AtomicInteger();
    private static final AtomicInteger OUTLINE_LOGS = new AtomicInteger();
    private static final AtomicInteger OUTLINE_APPLIED_LOGS = new AtomicInteger();
    private static final AtomicInteger TERMINAL_LOGS = new AtomicInteger();
    private static final AtomicInteger TERMINAL_APPLIED_LOGS = new AtomicInteger();
    private static final AtomicInteger NO_CONTEXT_STACK_LOGS = new AtomicInteger();

    private ColorContext() {}

    public static void enter(PlacedComponent placed, String source) {
        CURRENT.set(placed);
        SOURCE.set(source);
        if (DIAGNOSTICS && WRAP_LOGS.incrementAndGet() <= LOG_LIMIT) {
            PowergridColors.LOGGER.info("[PowerGrid Colors] draw wrap entered from '{}', component: {}",
                    source, placed == null ? "null" : placed.component.getClass().getSimpleName());
        }
    }

    public static void exit() {
        CURRENT.remove();
        SOURCE.remove();
    }

    private static void logNoContextCaller(String hookName) {
        if (DIAGNOSTICS && NO_CONTEXT_STACK_LOGS.incrementAndGet() <= 2) {
            StackTraceElement[] st = Thread.currentThread().getStackTrace();
            StringBuilder sb = new StringBuilder();
            sb.append("[PowerGrid Colors] ").append(hookName).append(" fired without context! Caller stacktrace:\n");
            for (int i = 3; i < Math.min(st.length, 12); i++) {
                sb.append("    at ").append(st[i].toString()).append("\n");
            }
            PowergridColors.LOGGER.warn(sb.toString().trim());
        }
    }

    public static int outline(int original) {
        PlacedComponent placed = CURRENT.get();
        if (DIAGNOSTICS && OUTLINE_LOGS.incrementAndGet() <= LOG_LIMIT) {
            PowergridColors.LOGGER.info("[PowerGrid Colors] outline hook, context: {}, source: {}",
                    placed != null, SOURCE.get());
        }
        if (placed == null) {
            logNoContextCaller("outline hook");
            return original;
        }

        ComponentColor color = placed.get(ColorProperties.OUTLINE_COLOR);
        if (color == null || color.isDefault()) return original;

        if (DIAGNOSTICS && OUTLINE_APPLIED_LOGS.incrementAndGet() <= LOG_LIMIT) {
            PowergridColors.LOGGER.info("[PowerGrid Colors] applied outline {} to {}", color, placed.component.getClass().getSimpleName());
        }
        return (original & 0xFF000000) | (color.argb & 0x00FFFFFF);
    }

    public static int terminal(int original) {
        PlacedComponent placed = CURRENT.get();
        if (DIAGNOSTICS && TERMINAL_LOGS.incrementAndGet() <= LOG_LIMIT) {
            PowergridColors.LOGGER.info("[PowerGrid Colors] terminal hook, context: {}, source: {}",
                    placed != null, SOURCE.get());
        }
        if (placed == null) {
            logNoContextCaller("terminal hook");
            return original;
        }
        if (!(placed.component instanceof ConnectorComponent)) return original;

        ComponentColor color = placed.get(ColorProperties.TERMINAL_COLOR);
        if (color == null || color.isDefault()) return original;

        if (DIAGNOSTICS && TERMINAL_APPLIED_LOGS.incrementAndGet() <= LOG_LIMIT) {
            PowergridColors.LOGGER.info("[PowerGrid Colors] applied terminal colour {} to connector", color);
        }
        return color.argb;
    }
}
