package dev.yarik.powergridcolors.mixin;

import dev.yarik.powergridcolors.ITraceColorLayer;
import org.patryk3211.powergrid.circuits.schematic.CircuitLayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Arrays;

/**
 * Mixin into CircuitLayer to store per-cell trace colors (256 bytes for 16x16 grid).
 */
@Mixin(CircuitLayer.class)
@SuppressWarnings("all")
public class CircuitLayerMixin implements ITraceColorLayer {
    @Unique
    private byte[] powergridColors$colors = new byte[256];

    @Override
    public byte[] powergridColors$getColors() {
        return powergridColors$colors;
    }

    @Override
    public void powergridColors$setColors(byte[] colors) {
        if (colors != null && colors.length == 256) {
            System.arraycopy(colors, 0, this.powergridColors$colors, 0, 256);
        } else {
            Arrays.fill(this.powergridColors$colors, (byte) 0);
        }
    }

    @Override
    public void powergridColors$setColor(int x, int y, byte colorId) {
        if (x >= 0 && x < 16 && y >= 0 && y < 16) {
            powergridColors$colors[y * 16 + x] = colorId;
        }
    }

    @Override
    public byte powergridColors$getColor(int x, int y) {
        if (x >= 0 && x < 16 && y >= 0 && y < 16) {
            return powergridColors$colors[y * 16 + x];
        }
        return 0;
    }

    @Override
    public void powergridColors$clearArea(int x1, int y1, int x2, int y2) {
        int minX = Math.max(0, Math.min(x1, x2));
        int maxX = Math.min(15, Math.max(x1, x2));
        int minY = Math.max(0, Math.min(y1, y2));
        int maxY = Math.min(15, Math.max(y1, y2));
        for (int y = minY; y <= maxY; y++) {
            for (int x = minX; x <= maxX; x++) {
                powergridColors$colors[y * 16 + x] = 0;
            }
        }
    }

    @Override
    public void powergridColors$copyFrom(ITraceColorLayer other) {
        if (other != null) {
            byte[] otherColors = other.powergridColors$getColors();
            if (otherColors != null && otherColors.length == 256) {
                System.arraycopy(otherColors, 0, this.powergridColors$colors, 0, 256);
                return;
            }
        }
        Arrays.fill(this.powergridColors$colors, (byte) 0);
    }

    @Inject(method = "from", at = @At("RETURN"), remap = false)
    private void powergridColors$from(CircuitLayer other, CallbackInfo ci) {
        powergridColors$copyFrom((ITraceColorLayer) other);
    }

    @Inject(method = "clear(IIII)V", at = @At("RETURN"), remap = false)
    private void powergridColors$clear(int x1, int y1, int x2, int y2, CallbackInfo ci) {
        powergridColors$clearArea(x1, y1, x2, y2);
    }
}
