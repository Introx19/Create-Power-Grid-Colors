package dev.yarik.powergridcolors.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.yarik.powergridcolors.ConnectorColorHelper;
import net.fabricmc.fabric.api.renderer.v1.render.RenderContext;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.patryk3211.powergrid.circuits.components.fabric.CircuitBoardModel;
import org.patryk3211.powergrid.circuits.schematic.PlacedComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.function.Supplier;

/**
 * Mixin into Fabric's CircuitBoardModel to tint and retexture the 3D connector model quads
 * on the circuit board in the world.
 */
@Mixin(CircuitBoardModel.class)
@SuppressWarnings("all")
public abstract class CircuitBoardModelMixin {

    @WrapOperation(
            method = "emitBlockQuads",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/resources/model/BakedModel;emitBlockQuads(Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;Ljava/util/function/Supplier;Lnet/fabricmc/fabric/api/renderer/v1/render/RenderContext;)V",
                    ordinal = 1
            )
    )
    private void powergridColors$colorConnectorQuads(
            BakedModel model,
            BlockAndTintGetter blockView,
            BlockState state,
            BlockPos pos,
            Supplier<RandomSource> randomSupplier,
            RenderContext context,
            Operation<Void> original,
            @Local PlacedComponent placed
    ) {
        RenderContext.QuadTransform transform = ConnectorColorHelper.createTransform(placed);
        if (transform != null) {
            context.pushTransform(transform);
            try {
                original.call(model, blockView, state, pos, randomSupplier, context);
            } finally {
                context.popTransform();
            }
        } else {
            original.call(model, blockView, state, pos, randomSupplier, context);
        }
    }
}
