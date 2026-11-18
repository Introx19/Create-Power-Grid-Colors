package dev.yarik.powergridcolors.client;

import dev.yarik.powergridcolors.ITraceColorLayer;
import dev.yarik.powergridcolors.TraceColorHelper;
import net.minecraft.client.gui.GuiGraphics;
import org.patryk3211.powergrid.circuits.schematic.CircuitLayer;
import org.patryk3211.powergrid.circuits.schematic.Line;

public final class TraceColorRenderer {
    private TraceColorRenderer() {}

    /**
     * Renders a circuit layer with per-cell colors while keeping seamless line connections
     * and proper padding.
     */
    public static void renderLayerColored(CircuitLayer layer, GuiGraphics ctx, int xOffset, int yOffset, int scale, int defaultColor) {
        ITraceColorLayer colorLayer = (ITraceColorLayer) layer;

        // 1. Vertical Lines
        for (Line line : layer.readVerticalLines()) {
            int x = line.position();
            int startY = line.start();
            int endY = line.end();

            int segStart = startY;
            int currentResolvedColor = TraceColorHelper.resolveColor(colorLayer.powergridColors$getColor(x, startY), defaultColor);

            for (int y = startY + 1; y <= endY; y++) {
                int col = TraceColorHelper.resolveColor(colorLayer.powergridColors$getColor(x, y), defaultColor);
                if (col != currentResolvedColor) {
                    drawVerticalSegment(x, segStart, y - 1, startY, endY, ctx, xOffset, yOffset, scale, currentResolvedColor);
                    segStart = y;
                    currentResolvedColor = col;
                }
            }
            drawVerticalSegment(x, segStart, endY, startY, endY, ctx, xOffset, yOffset, scale, currentResolvedColor);
        }

        // 2. Horizontal Lines
        boolean isSemiTransparent = (defaultColor & 0xFF000000) != 0xFF000000;

        for (Line line : layer.readHorizontalLines()) {
            int y = line.position();
            int startX = line.start();
            int endX = line.end();

            if (isSemiTransparent) {
                // When semi-transparent, skip intersections with vertical traces to avoid darker squares
                int curStartX = layer.hasVerticalTrace(startX, y) ?
                        startX * scale + scale + xOffset - TraceColorHelper.TRACE_PADDING :
                        startX * scale + xOffset + TraceColorHelper.TRACE_PADDING;

                int startYPixel = y * scale + yOffset + TraceColorHelper.TRACE_PADDING;
                int endYPixel = y * scale + scale + yOffset - TraceColorHelper.TRACE_PADDING;

                int curColor = TraceColorHelper.resolveColor(colorLayer.powergridColors$getColor(startX, y), defaultColor);

                for (int x = startX + 1; x <= endX; x++) {
                    int nextColor = TraceColorHelper.resolveColor(colorLayer.powergridColors$getColor(x, y), defaultColor);
                    boolean hasVertical = layer.hasVerticalTrace(x, y);

                    if (hasVertical || nextColor != curColor) {
                        int flushEndX = hasVertical ?
                                x * scale + xOffset + TraceColorHelper.TRACE_PADDING :
                                x * scale + xOffset;

                        if (flushEndX > curStartX) {
                            ctx.fill(curStartX, startYPixel, flushEndX, endYPixel, curColor);
                        }

                        curStartX = hasVertical ?
                                x * scale + scale + xOffset - TraceColorHelper.TRACE_PADDING :
                                x * scale + xOffset;
                        curColor = nextColor;
                    }

                    if (x == endX) {
                        int finalEndX = x * scale + scale + xOffset - TraceColorHelper.TRACE_PADDING;
                        if (finalEndX > curStartX) {
                            ctx.fill(curStartX, startYPixel, finalEndX, endYPixel, curColor);
                        }
                    }
                }
            } else {
                // Opaque mode: group contiguous segments by color
                int segStart = startX;
                int currentResolvedColor = TraceColorHelper.resolveColor(colorLayer.powergridColors$getColor(startX, y), defaultColor);

                for (int x = startX + 1; x <= endX; x++) {
                    int col = TraceColorHelper.resolveColor(colorLayer.powergridColors$getColor(x, y), defaultColor);
                    if (col != currentResolvedColor) {
                        drawHorizontalSegment(y, segStart, x - 1, startX, endX, ctx, xOffset, yOffset, scale, currentResolvedColor);
                        segStart = x;
                        currentResolvedColor = col;
                    }
                }
                drawHorizontalSegment(y, segStart, endX, startX, endX, ctx, xOffset, yOffset, scale, currentResolvedColor);
            }
        }
    }

    private static void drawVerticalSegment(int x, int segStart, int segEnd, int lineStart, int lineEnd,
                                            GuiGraphics ctx, int xOffset, int yOffset, int scale, int color) {
        int left = x * scale + xOffset + TraceColorHelper.TRACE_PADDING;
        int right = x * scale + scale + xOffset - TraceColorHelper.TRACE_PADDING;
        int top = segStart * scale + yOffset + (segStart == lineStart ? TraceColorHelper.TRACE_PADDING : 0);
        int bottom = segEnd * scale + scale + yOffset - (segEnd == lineEnd ? TraceColorHelper.TRACE_PADDING : 0);

        ctx.fill(left, top, right, bottom, color);
    }

    private static void drawHorizontalSegment(int y, int segStart, int segEnd, int lineStart, int lineEnd,
                                              GuiGraphics ctx, int xOffset, int yOffset, int scale, int color) {
        int left = segStart * scale + xOffset + (segStart == lineStart ? TraceColorHelper.TRACE_PADDING : 0);
        int right = segEnd * scale + scale + xOffset - (segEnd == lineEnd ? TraceColorHelper.TRACE_PADDING : 0);
        int top = y * scale + yOffset + TraceColorHelper.TRACE_PADDING;
        int bottom = y * scale + scale + yOffset - TraceColorHelper.TRACE_PADDING;

        ctx.fill(left, top, right, bottom, color);
    }
}
