package dev.yarik.powergridcolors.network;

/**
 * Tracks whether the currently connected server has {@code powergrid_colors} installed.
 * <p>
 * Defaults to {@code false}. Set to {@code true} in singleplayer or upon receiving
 * {@link PresencePongS2CPayload} from the server, and reset on disconnect.
 */
public final class ServerPresence {
    private static volatile boolean modPresentOnServer = false;

    private ServerPresence() {}

    public static boolean isModPresentOnServer() {
        return modPresentOnServer;
    }

    public static void setModPresentOnServer(boolean present) {
        modPresentOnServer = present;
    }

    public static void reset() {
        modPresentOnServer = false;
    }
}
