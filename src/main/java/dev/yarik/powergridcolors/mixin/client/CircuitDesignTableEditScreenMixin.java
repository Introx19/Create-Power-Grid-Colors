package dev.yarik.powergridcolors.mixin.client;

import dev.yarik.powergridcolors.ComponentColor;
import dev.yarik.powergridcolors.ITraceColorLayer;
import dev.yarik.powergridcolors.PcbTheme;
import dev.yarik.powergridcolors.PcbThemeManager;
import dev.yarik.powergridcolors.TraceColorManager;
import dev.yarik.powergridcolors.client.LocalColorCache;
import dev.yarik.powergridcolors.network.ServerPresence;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.patryk3211.powergrid.circuits.editor.CircuitDesignTableEditScreen;
import org.patryk3211.powergrid.circuits.schematic.CircuitLayer;
import org.patryk3211.powergrid.circuits.schematic.CircuitSchematic;
import org.patryk3211.powergrid.circuits.schematic.CircuitSchematicRender;
import org.patryk3211.powergrid.circuits.schematic.Line;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.lang.reflect.Field;
import java.util.List;

@Mixin(CircuitDesignTableEditScreen.class)
@SuppressWarnings("all")
public abstract class CircuitDesignTableEditScreenMixin {
    @Shadow private EditBox nameField;
    @Shadow private boolean backLayer;
    @Shadow @Final private CircuitSchematic schematic;
    @Shadow private List<Line> fgLines;
    @Shadow private List<Line> bgLines;

    @Unique
    private boolean powergridColors$isConnectActive = false;

    @Unique
    private boolean powergridColors$paletteOpen = false;

    @Unique
    private boolean powergridColors$substrateDrawnThisFrame = false;

    @Unique
    private static Field powergridColors$connectBtnField;

    @Unique
    private static java.lang.reflect.Method powergridColors$getToolTipMethod;

    @Unique
    private int powergridColors$lastAltCellX = -1;

    @Unique
    private int powergridColors$lastAltCellY = -1;

    @Unique
    private CircuitSchematic.Layer powergridColors$lastAltLayer = null;

    @Unique
    private final java.util.List<int[]> powergridColors$cachedAltCells = new java.util.ArrayList<>();

    @Unique
    private void powergridColors$silenceCreateTooltip() {
        try {
            if (powergridColors$connectBtnField == null) {
                powergridColors$connectBtnField = CircuitDesignTableEditScreen.class.getDeclaredField("connectBtn");
                powergridColors$connectBtnField.setAccessible(true);
            }
            Object btn = powergridColors$connectBtnField.get(this);
            if (btn != null) {
                if (powergridColors$getToolTipMethod == null) {
                    powergridColors$getToolTipMethod = btn.getClass().getMethod("getToolTip");
                    powergridColors$getToolTipMethod.setAccessible(true);
                }
                Object toolTipObj = powergridColors$getToolTipMethod.invoke(btn);
                if (toolTipObj instanceof List<?> list) {
                    list.clear();
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private int powergridColors$getButtonX() {
        return nameField != null ? nameField.getX() + 150 : 0;
    }

    private int powergridColors$getThemeButtonY() {
        return nameField != null ? nameField.getY() + 20 : 0; // topPos + 23
    }

    private int powergridColors$getConnectButtonY() {
        return nameField != null ? nameField.getY() + 80 : 0; // topPos + 83
    }

    private int powergridColors$getBoardX() {
        return nameField != null ? nameField.getX() + 9 : 0;
    }

    private int powergridColors$getBoardY() {
        return nameField != null ? nameField.getY() + 19 : 0;
    }

    @Inject(method = "init", at = @At("RETURN"))
    private void powergridColors$onInitReturn(CallbackInfo ci) {
        powergridColors$silenceCreateTooltip();
        if (!ServerPresence.isModPresentOnServer()) {
            var menu = ((com.simibubi.create.foundation.gui.menu.AbstractSimiContainerScreen<?>) (Object) this).getMenu();
            if (menu instanceof org.patryk3211.powergrid.circuits.editor.AbstractCircuitDesignTableMenu<?> tableMenu
                    && tableMenu.contentHolder != null) {
                LocalColorCache.applyTo(this.schematic, tableMenu.contentHolder.getLevel(), tableMenu.contentHolder.getBlockPos());
            } else {
                LocalColorCache.applyTo(this.schematic);
            }
        }
    }

    @Inject(method = "save", at = @At("HEAD"), remap = false)
    private void powergridColors$onSaveHead(CallbackInfo ci) {
        if (!ServerPresence.isModPresentOnServer()) {
            var menu = ((com.simibubi.create.foundation.gui.menu.AbstractSimiContainerScreen<?>) (Object) this).getMenu();
            if (menu instanceof org.patryk3211.powergrid.circuits.editor.AbstractCircuitDesignTableMenu<?> tableMenu
                    && tableMenu.contentHolder != null) {
                LocalColorCache.saveFrom(this.schematic, tableMenu.contentHolder.getLevel(), tableMenu.contentHolder.getBlockPos());
            } else {
                LocalColorCache.saveFrom(this.schematic);
            }
        }
    }

    @Inject(method = "toolSelect(Lorg/patryk3211/powergrid/circuits/editor/CircuitDesignTableEditScreen$Tool;)V", at = @At("HEAD"), remap = false)
    private void powergridColors$onToolSelectHead(@Coerce Object tool, CallbackInfo ci) {
        if (tool != null && tool.toString().equals("CONNECT")) {
            // Left click only selects the tool without cycling color
            this.powergridColors$isConnectActive = true;
        } else {
            this.powergridColors$isConnectActive = false;
        }
    }

    @Inject(method = "placeTrace", at = @At("HEAD"), remap = false)
    private void powergridColors$onPlaceTrace(int x1, int y1, int x2, int y2, int clickX, int clickY, CallbackInfoReturnable<?> cir) {
        powergridColors$lastAltCellX = -1;
        powergridColors$lastAltCellY = -1;
        powergridColors$cachedAltCells.clear();

        if (x1 == x2 && y1 == y2) return;
        CircuitLayer layer = backLayer ? schematic.back() : schematic.front();
        ITraceColorLayer colorLayer = (ITraceColorLayer) layer;
        byte colorId = (byte) TraceColorManager.getSelectedColor().ordinal();

        if (x1 == x2) {
            int minY = Math.min(y1, y2);
            int maxY = Math.max(y1, y2);
            for (int y = minY; y <= maxY; y++) {
                colorLayer.powergridColors$setColor(x1, y, colorId);
            }
        } else {
            int minX = Math.min(x1, x2);
            int maxX = Math.max(x1, x2);
            for (int x = minX; x <= maxX; x++) {
                colorLayer.powergridColors$setColor(x, y1, colorId);
            }
        }
    }

    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void powergridColors$onKeyPressed(int keyCode, int scanCode, int modifiers, CallbackInfoReturnable<Boolean> cir) {
        if (keyCode == 256 && powergridColors$paletteOpen) { // ESC closes palette
            powergridColors$paletteOpen = false;
            cir.setReturnValue(true);
            return;
        }

        if (nameField != null && nameField.isFocused()) {
            return;
        }

        if (this.powergridColors$isConnectActive) {
            if (keyCode == 86 /* GLFW_KEY_V */) {
                TraceColorManager.cycleNext();
                cir.setReturnValue(true);
            } else if (keyCode == 67 /* GLFW_KEY_C */) {
                TraceColorManager.cyclePrev();
                cir.setReturnValue(true);
            }
        }
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void powergridColors$onMouseClicked(double mouseX, double mouseY, int button, CallbackInfoReturnable<Boolean> cir) {
        if (this.nameField == null) return;
        int bx = powergridColors$getButtonX();
        int by = powergridColors$getConnectButtonY();
        int themeBtnY = powergridColors$getThemeButtonY();
        int bpX = powergridColors$getBoardX();
        int bpY = powergridColors$getBoardY();

        // Invalidate Alt cache if interacting with the board
        if (mouseX >= bpX && mouseX <= bpX + 128 && mouseY >= bpY && mouseY <= bpY + 128) {
            powergridColors$lastAltCellX = -1;
            powergridColors$lastAltCellY = -1;
            powergridColors$cachedAltCells.clear();
        }

        // 1. Check palette interaction if open (to the right of the button column)
        if (powergridColors$paletteOpen) {
            int pw = 59, ph = 59;
            int px = bx + 22;
            int py = by - 16;

            if (mouseX >= px && mouseX <= px + pw && mouseY >= py && mouseY <= py + ph) {
                ComponentColor[] colors = TraceColorManager.getTraceColors();
                for (int i = 0; i < Math.min(16, colors.length); i++) {
                    int col = i % 4;
                    int row = i / 4;
                    int cx = px + 4 + col * 13;
                    int cy = py + 4 + row * 13;
                    if (mouseX >= cx && mouseX <= cx + 11 && mouseY >= cy && mouseY <= cy + 11) {
                        TraceColorManager.setSelectedColor(colors[i]);
                        powergridColors$paletteOpen = false;
                        cir.setReturnValue(true);
                        return;
                    }
                }
                cir.setReturnValue(true);
                return;
            } else if (!(mouseX >= bx && mouseX <= bx + 18 && mouseY >= by && mouseY <= by + 18)) {
                // Click outside palette closes it
                powergridColors$paletteOpen = false;
            }
        }

        // 2. Click Theme Button (topPos + 23)
        if (mouseX >= bx && mouseX <= bx + 18 && mouseY >= themeBtnY && mouseY <= themeBtnY + 18) {
            if (button == 1) {
                PcbThemeManager.cyclePrev();
            } else {
                PcbThemeManager.cycleNext();
            }
            cir.setReturnValue(true);
            return;
        }

        // 3. Right-click on Connect Button: toggle color palette popup!
        if (mouseX >= bx && mouseX <= bx + 18 && mouseY >= by && mouseY <= by + 18) {
            if (button == 1) { // Right Click
                powergridColors$paletteOpen = !powergridColors$paletteOpen;
                cir.setReturnValue(true);
            }
        }
    }

    @Inject(method = "renderBg", at = @At("HEAD"))
    private void powergridColors$onRenderBgHead(GuiGraphics ctx, float delta, int mouseX, int mouseY, CallbackInfo ci) {
        this.powergridColors$substrateDrawnThisFrame = false;
    }

    // Inject PCB Substrate theme overlay before any traces are drawn in renderBg
    @Inject(
            method = "renderBg",
            at = @At(value = "INVOKE", target = "Lorg/patryk3211/powergrid/circuits/schematic/CircuitSchematicRender;renderLayer(Ljava/util/List;Lnet/minecraft/client/gui/GuiGraphics;IIII)V", remap = false)
    )
    private void powergridColors$renderPcbSubstrate(GuiGraphics ctx, float delta, int mouseX, int mouseY, CallbackInfo ci) {
        if (!powergridColors$substrateDrawnThisFrame) {
            powergridColors$substrateDrawnThisFrame = true;
            PcbTheme theme = PcbThemeManager.getCurrentTheme();
            if (theme != PcbTheme.DEFAULT) {
                int bpX = powergridColors$getBoardX();
                int bpY = powergridColors$getBoardY();

                // 1. Fill base PCB substrate color
                ctx.fill(bpX, bpY, bpX + 128, bpY + 128, theme.baseColor);

                // 2. Render subtle alternating grid checkerboard (matching PowerGrid's native style)
                for (int cy = 0; cy < 16; cy++) {
                    for (int cx = 0; cx < 16; cx++) {
                        if ((cx + cy) % 2 == 1) {
                            ctx.fill(bpX + cx * 8, bpY + cy * 8, bpX + cx * 8 + 8, bpY + cy * 8 + 8, 0x1A000000);
                        }
                    }
                }
            }
        }
    }

    @com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation(
            method = "renderBg",
            at = @At(value = "INVOKE", target = "Lorg/patryk3211/powergrid/circuits/schematic/CircuitSchematicRender;renderLayer(Ljava/util/List;Lnet/minecraft/client/gui/GuiGraphics;IIII)V", remap = false)
    )
    private void powergridColors$renderEditorLayerColored(
            List<Line> lines,
            GuiGraphics ctx,
            int xOffset,
            int yOffset,
            int scale,
            int color,
            com.llamalad7.mixinextras.injector.wrapoperation.Operation<Void> original
    ) {
        if (lines == this.fgLines) {
            dev.yarik.powergridcolors.client.TraceColorRenderer.renderLayerColored(schematic.front(), ctx, xOffset, yOffset, scale, color);
        } else if (lines == this.bgLines) {
            dev.yarik.powergridcolors.client.TraceColorRenderer.renderLayerColored(schematic.back(), ctx, xOffset, yOffset, scale, color);
        } else {
            original.call(lines, ctx, xOffset, yOffset, scale, color);
        }
    }

    @Inject(method = "render", at = @At("HEAD"))
    private void powergridColors$onRenderHead(GuiGraphics ctx, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        powergridColors$silenceCreateTooltip();
    }

    @Inject(method = "render", at = @At("RETURN"))
    private void powergridColors$renderOverlayAndUI(GuiGraphics ctx, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (this.nameField == null) return;
        int bx = powergridColors$getButtonX();
        int by = powergridColors$getConnectButtonY();
        int themeBtnY = powergridColors$getThemeButtonY();
        int bpX = powergridColors$getBoardX();
        int bpY = powergridColors$getBoardY();
        Minecraft mc = Minecraft.getInstance();

        // 1. Draw Theme Button
        PcbTheme currentTheme = PcbThemeManager.getCurrentTheme();
        ctx.fill(bx, themeBtnY, bx + 18, themeBtnY + 18, 0xFF2A2A30);
        ctx.fill(bx + 1, themeBtnY + 1, bx + 17, themeBtnY + 17, currentTheme.iconColor);
        ctx.renderOutline(bx, themeBtnY, 18, 18, 0xFF555566);
        // Miniature PCB copper pad icons inside the theme button
        ctx.fill(bx + 3, themeBtnY + 3, bx + 6, themeBtnY + 6, 0xFFFFB300);
        ctx.fill(bx + 12, themeBtnY + 3, bx + 15, themeBtnY + 6, 0xFFFFB300);
        ctx.fill(bx + 3, themeBtnY + 12, bx + 6, themeBtnY + 15, 0xFFFFB300);
        ctx.fill(bx + 12, themeBtnY + 12, bx + 15, themeBtnY + 15, 0xFFFFB300);
        ctx.fill(bx + 6, themeBtnY + 7, bx + 12, themeBtnY + 11, 0xFFE0E0E0);

        // Theme Button Tooltip to the RIGHT
        if (mouseX >= bx && mouseX <= bx + 18 && mouseY >= themeBtnY && mouseY <= themeBtnY + 18 && !powergridColors$paletteOpen) {
            List<Component> themeTooltip = List.of(
                    Component.translatable("powergrid_colors.gui.theme_tooltip", currentTheme.getDisplayName()),
                    Component.translatable("powergrid_colors.gui.theme_controls")
            );
            ctx.renderComponentTooltip(mc.font, themeTooltip, bx + 22, themeBtnY);
        }

        // 2. Draw Wire Color Indicator Bar on Connect button
        int color = TraceColorManager.getIndicatorColor();
        ctx.fill(bx + 3, by + 14, bx + 15, by + 16, color);

        // Connect Button Tooltip to the RIGHT (in 2 separate lines, no overlap)
        if (mouseX >= bx && mouseX <= bx + 18 && mouseY >= by && mouseY <= by + 18 && !powergridColors$paletteOpen) {
            ctx.renderComponentTooltip(mc.font, TraceColorManager.getTooltipLines(), bx + 22, by);
        }

        // 3. Alt-held Wire Trace Continuity Highlight (pulsing amber fill + crisp white outline, no text labels)
        if (Screen.hasAltDown()) {
            int mx = (int) (mouseX - bpX);
            int my = (int) (mouseY - bpY);
            if (mx >= 0 && mx < 128 && my >= 0 && my < 128) {
                int gx = mx / 8;
                int gy = my / 8;
                CircuitSchematic.Layer layer = backLayer ? CircuitSchematic.Layer.BACK : CircuitSchematic.Layer.FRONT;
                CircuitLayer activeLayer = backLayer ? schematic.back() : schematic.front();
                if (activeLayer.get(gx, gy) || schematic.isPad(gx, gy)) {
                    if (gx != powergridColors$lastAltCellX || gy != powergridColors$lastAltCellY || layer != powergridColors$lastAltLayer) {
                        powergridColors$lastAltCellX = gx;
                        powergridColors$lastAltCellY = gy;
                        powergridColors$lastAltLayer = layer;
                        powergridColors$cachedAltCells.clear();

                        CircuitSchematic.VisitMap visitMap = new CircuitSchematic.VisitMap();
                        schematic.flood(layer, gx, gy, visitMap);

                        for (int cy = 0; cy < 16; cy++) {
                            for (int cx = 0; cx < 16; cx++) {
                                if (!visitMap.canVisit(layer, cx, cy)) {
                                    powergridColors$cachedAltCells.add(new int[]{cx, cy});
                                }
                            }
                        }
                    }

                    long time = System.currentTimeMillis();
                    float pulse = (float) (0.6f + 0.4f * Math.sin(time / 200.0));
                    int fillAlpha = (int) (pulse * 190);
                    int highlightColor = (fillAlpha << 24) | 0x00FFEB3B; // Neon amber fill
                    int outlineBlack = 0xEE000000; // Crisp black border for maximum contrast against yellow/bright wires

                    for (int[] cell : powergridColors$cachedAltCells) {
                        int cellX = bpX + cell[0] * 8;
                        int cellY = bpY + cell[1] * 8;
                        // 1. Pulsing amber fill
                        ctx.fill(cellX + 1, cellY + 1, cellX + 7, cellY + 7, highlightColor);
                        // 2. Crisp black border for maximum contrast
                        ctx.renderOutline(cellX + 1, cellY + 1, 6, 6, outlineBlack);
                    }

                    // Hovered cell marker (black inner outline + electric cyan outer box)
                    int hx = bpX + gx * 8;
                    int hy = bpY + gy * 8;
                    ctx.renderOutline(hx, hy, 8, 8, 0xFF000000);
                    ctx.renderOutline(hx - 1, hy - 1, 10, 10, 0xFF00E5FF);
                } else {
                    powergridColors$lastAltCellX = -1;
                    powergridColors$lastAltCellY = -1;
                    powergridColors$cachedAltCells.clear();
                }
            } else {
                powergridColors$lastAltCellX = -1;
                powergridColors$lastAltCellY = -1;
                powergridColors$cachedAltCells.clear();
            }
        } else {
            powergridColors$lastAltCellX = -1;
            powergridColors$lastAltCellY = -1;
            powergridColors$cachedAltCells.clear();
        }

        // 4. Color Palette Popup (opens to the right of the button column)
        if (powergridColors$paletteOpen) {
            int pw = 59, ph = 59;
            int px = bx + 22; // To the right of the button!
            int py = by - 16;

            ctx.fill(px, py, px + pw, py + ph, 0xF21C1C22);
            ctx.renderOutline(px, py, pw, ph, 0xFF5C5C6E);

            ComponentColor[] colors = TraceColorManager.getTraceColors();
            Component hoveredTooltip = null;

            for (int i = 0; i < Math.min(16, colors.length); i++) {
                int col = i % 4;
                int row = i / 4;
                int cx = px + 4 + col * 13;
                int cy = py + 4 + row * 13;
                ComponentColor c = colors[i];
                int fill = c.isDefault() ? 0xFFFFFFFF : c.argb;

                ctx.fill(cx, cy, cx + 11, cy + 11, fill);

                if (c == TraceColorManager.getSelectedColor()) {
                    ctx.renderOutline(cx - 1, cy - 1, 13, 13, 0xFFFFD700); // Selected gold outline
                } else {
                    ctx.renderOutline(cx, cy, 11, 11, 0x33FFFFFF);
                }

                if (mouseX >= cx && mouseX <= cx + 11 && mouseY >= cy && mouseY <= cy + 11) {
                    ctx.renderOutline(cx - 1, cy - 1, 13, 13, 0xFFFFFFFF);
                    hoveredTooltip = TraceColorManager.getColorComponent(c);
                }
            }

            if (hoveredTooltip != null) {
                ctx.renderTooltip(mc.font, hoveredTooltip, (int) mouseX, (int) mouseY);
            }
        }
    }
}
