package dev.yarik.powergridcolors.client;

import dev.yarik.powergridcolors.ITraceColorLayer;
import dev.yarik.powergridcolors.TraceColorHelper;
import net.minecraft.client.gui.GuiGraphics;
import org.patryk3211.powergrid.circuits.schematic.CircuitLayer;
import org.patryk3211.powergrid.circuits.schematic.Line;

import java.util.ArrayList;
import java.util.List;

public final class TraceColorRenderer {
    private TraceColorRenderer() {}

    /**
     * Renders a circuit layer with per-cell colors while keeping seamless line connections
     * and proper padding (adapted for PowerGrid 0.5.4.1 calculateLines()).
     */
    public static void renderLayerColored(CircuitLayer layer, GuiGraphics ctx, int xOffset, int yOffset, int scale, int defaultColor) {
        if (layer == null) return;
        ITraceColorLayer colorLayer = (ITraceColorLayer) layer;

        List<Line> allLines = layer.calculateLines();
        List<Line> verticalLines = new ArrayList<>();
        List<Line> horizontalLines = new ArrayList<>();
        boolean[] verticalMask = new boolean[256];

        for (Line line : allLines) {
            if (line.vertical()) {
                verticalLines.add(line);
                int x = line.position();
                for (int y = line.start(); y < line.end(); y++) {
                    if (x >= 0 && x < 16 && y >= 0 && y < 16) {
                        verticalMask[y * 16 + x] = true;
                    }
                }
            } else {
                horizontalLines.add(line);
            }
        }

        // 1. Vertical Lines
        for (Line line : verticalLines) {
            int x = line.position();
            int startY = line.start();
            int endY = line.end() - 1;
            if (endY < startY) continue;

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

        for (Line line : horizontalLines) {
            int y = line.position();
            int startX = line.start();
            int endX = line.end() - 1;
            if (endX < startX) continue;

            if (isSemiTransparent) {
                int curStartX = verticalMask[y * 16 + startX] ?
                        startX * scale + scale + xOffset - TraceColorHelper.TRACE_PADDING :
                        startX * scale + xOffset + TraceColorHelper.TRACE_PADDING;

                int startYPixel = y * scale + yOffset + TraceColorHelper.TRACE_PADDING;
                int endYPixel = y * scale + scale + yOffset - TraceColorHelper.TRACE_PADDING;

                int curColor = TraceColorHelper.resolveColor(colorLayer.powergridColors$getColor(startX, y), defaultColor);

                for (int x = startX + 1; x <= endX; x++) {
                    int nextColor = TraceColorHelper.resolveColor(colorLayer.powergridColors$getColor(x, y), defaultColor);
                    boolean hasVertical = verticalMask[y * 16 + x];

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
