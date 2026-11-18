package dev.yarik.powergridcolors;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.neoforged.neoforge.client.model.IQuadTransformer;
import net.neoforged.neoforge.client.model.QuadTransformers;
import org.patryk3211.powergrid.circuits.components.ConnectorComponent;
import org.patryk3211.powergrid.circuits.schematic.PlacedComponent;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Handles coloring the 3D model of the connector on the circuit board in the world.
 * Retextures and tints the base casing (element 0 in connector.json, where y <= 1.01 / 16)
 * using white_concrete sprite so colors (especially White) render cleanly and brightly,
 * leaving the copper terminal pin in its original metallic color.
 */
@SuppressWarnings("all")
public final class ConnectorColorHelper {
    private static final AtomicInteger CONNECTOR_MODEL_LOGS = new AtomicInteger();
    private static final ResourceLocation WHITE_CONCRETE = ResourceLocation.withDefaultNamespace("block/white_concrete");

    private ConnectorColorHelper() {}

    public static List<BakedQuad> prepareQuads(List<BakedQuad> quads, PlacedComponent placed) {
        if (placed == null || !(placed.component instanceof ConnectorComponent) || quads.isEmpty()) {
            return quads;
        }

        ComponentColor color = placed.get(ColorProperties.TERMINAL_COLOR);
        if (color == null || color.isDefault()) {
            return quads;
        }

        if (CONNECTOR_MODEL_LOGS.incrementAndGet() <= 6) {
            PowergridColors.LOGGER.info("[PowerGrid Colors] Applying 3D connector base color {} at ({}, {}) with white concrete base",
                    color, placed.x, placed.y);
        }

        TextureAtlas atlas = Minecraft.getInstance().getModelManager().getAtlas(InventoryMenu.BLOCK_ATLAS);
        TextureAtlasSprite whiteSprite = atlas != null ? atlas.getSprite(WHITE_CONCRETE) : null;

        int abgr = QuadTransformers.toABGR(color.argb);

        List<BakedQuad> result = new ArrayList<>(quads.size());
        for (BakedQuad quad : quads) {
            if (isBaseQuad(quad)) {
                int[] vertices = quad.getVertices().clone();
                TextureAtlasSprite oldSprite = quad.getSprite();
                TextureAtlasSprite targetSprite = (whiteSprite != null) ? whiteSprite : oldSprite;

                for (int i = 0; i < 4; i++) {
                    int offset = i * IQuadTransformer.STRIDE;

                    if (targetSprite != oldSprite && oldSprite != null) {
                        float u = Float.intBitsToFloat(vertices[offset + IQuadTransformer.UV0]);
                        float v = Float.intBitsToFloat(vertices[offset + IQuadTransformer.UV0 + 1]);

                        float normU = oldSprite.getUOffset(u);
                        float normV = oldSprite.getVOffset(v);

                        float newU = targetSprite.getU(normU);
                        float newV = targetSprite.getV(normV);

                        vertices[offset + IQuadTransformer.UV0] = Float.floatToRawIntBits(newU);
                        vertices[offset + IQuadTransformer.UV0 + 1] = Float.floatToRawIntBits(newV);
                    }

                    vertices[offset + IQuadTransformer.COLOR] = abgr;
                }

                result.add(new BakedQuad(vertices, quad.getTintIndex(), quad.getDirection(), targetSprite, quad.isShade()));
            } else {
                result.add(quad);
            }
        }
        return result;
    }

    /**
     * Checks if a baked quad belongs to the connector base casing (element 0).
     * In connector.json, element 0 is [3, 0, 3] to [13, 1, 13] (in block units: y from 0 to 1/16 = 0.0625).
     * Element 1 (copper pin) is [5, 1, 5] to [11, 2, 11] (y from 1/16 to 2/16).
     * A quad belongs to element 0 if all its 4 vertices have y <= 1.01 / 16 (allowing minor float inaccuracy).
     */
    private static boolean isBaseQuad(BakedQuad quad) {
        int[] vertices = quad.getVertices();
        for (int i = 0; i < 4; i++) {
            float y = Float.intBitsToFloat(vertices[i * IQuadTransformer.STRIDE + IQuadTransformer.POSITION + 1]);
            if (y > (1.01f / 16f)) {
                return false;
            }
        }
        return true;
    }
}
