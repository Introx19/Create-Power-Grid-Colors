package dev.yarik.powergridcolors;

import net.fabricmc.fabric.api.renderer.v1.render.RenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import org.patryk3211.powergrid.circuits.components.ConnectorComponent;
import org.patryk3211.powergrid.circuits.schematic.PlacedComponent;

/**
 * Handles coloring the 3D model of the connector on the circuit board in the world on Fabric.
 */
@SuppressWarnings("all")
public final class ConnectorColorHelper {
    private static final ResourceLocation WHITE_CONCRETE = new ResourceLocation("minecraft", "block/white_concrete");

    private ConnectorColorHelper() {}

    public static RenderContext.QuadTransform createTransform(PlacedComponent placed) {
        if (placed == null || !(placed.component instanceof ConnectorComponent)) {
            return null;
        }
        if (!placed.has(ColorProperties.TERMINAL_COLOR)) {
            return null;
        }
        ComponentColor color = placed.get(ColorProperties.TERMINAL_COLOR);
        if (color == null || color.isDefault()) {
            return null;
        }

        final int argb = color.argb;
        TextureAtlasSprite whiteSprite = null;
        try {
            whiteSprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(WHITE_CONCRETE);
        } catch (Throwable ignored) {
        }
        final TextureAtlasSprite targetSprite = whiteSprite;

        return quad -> {
            float maxY = -100f;
            for (int i = 0; i < 4; i++) {
                float y = quad.y(i);
                if (y > maxY) maxY = y;
            }
            if (maxY <= 1.01f / 16.0f) {
                quad.color(argb, argb, argb, argb);
                if (targetSprite != null) {
                    float u0 = targetSprite.getU0();
                    float u1 = targetSprite.getU1();
                    float v0 = targetSprite.getV0();
                    float v1 = targetSprite.getV1();
                    quad.uv(0, u0, v0);
                    quad.uv(1, u0, v1);
                    quad.uv(2, u1, v1);
                    quad.uv(3, u1, v0);
                }
            }
            return true;
        };
    }
}
