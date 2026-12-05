package dev.yarik.powergridcolors.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.yarik.powergridcolors.ConnectorColorHelper;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraftforge.client.model.IQuadTransformer;
import org.patryk3211.powergrid.circuits.components.forge.CircuitBoardModel;
import org.patryk3211.powergrid.circuits.schematic.PlacedComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

/**
 * Mixin into CircuitBoardModel to tint and retexture the 3D connector model quads
 * on the circuit board in the world.
 */
@Mixin(CircuitBoardModel.class)
@SuppressWarnings("all")
public abstract class CircuitBoardModelMixin {

    @WrapOperation(
            method = "getQuads(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;Lnet/minecraft/util/RandomSource;Lnet/minecraftforge/client/model/data/ModelData;Lnet/minecraft/client/renderer/RenderType;)Ljava/util/List;",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraftforge/client/model/IQuadTransformer;process(Ljava/util/List;)Ljava/util/List;",
                    ordinal = 0
            ),
            remap = false
    )
    private List<BakedQuad> powergridColors$colorConnectorQuads(
            IQuadTransformer transformer,
            List<BakedQuad> quads,
            Operation<List<BakedQuad>> original,
            @Local PlacedComponent placed
    ) {
        List<BakedQuad> prepared = ConnectorColorHelper.prepareQuads(quads, placed);
        return original.call(transformer, prepared);
    }
}
