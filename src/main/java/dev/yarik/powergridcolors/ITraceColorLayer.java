package dev.yarik.powergridcolors;

/**
 * Interface implemented on CircuitLayer via mixin to store and manage
 * per-cell trace colors on the 16x16 grid.
 */
public interface ITraceColorLayer {
    byte[] powergridColors$getColors();
    void powergridColors$setColors(byte[] colors);
    void powergridColors$setColor(int x, int y, byte colorId);
    byte powergridColors$getColor(int x, int y);
    void powergridColors$clearArea(int x1, int y1, int x2, int y2);
    void powergridColors$copyFrom(ITraceColorLayer other);
}
