package dev.yarik.powergridcolors.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.yarik.powergridcolors.ConnectorColorHelper;
import net.fabricmc.fabric.api.renderer.v1.render.RenderContext;
import org.patryk3211.powergrid.circuits.components.fabric.CircuitBoardModel;
import org.patryk3211.powergrid.circuits.schematic.PlacedComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Mixin into Fabric's CircuitBoardModel to tint and retexture the 3D connector model quads
 * after OffsetTransform / RotateOffsetTransform runs (which would otherwise overwrite color with -1).
 */
@Mixin(CircuitBoardModel.class)
@SuppressWarnings("all")
public abstract class CircuitBoardModelMixin {

    @WrapOperation(
            method = "emitBlockQuads",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/fabricmc/fabric/api/renderer/v1/render/RenderContext;pushTransform(Lnet/fabricmc/fabric/api/renderer/v1/render/RenderContext$QuadTransform;)V",
                    ordinal = 1
            )
    )
    private void powergridColors$wrapRotateOffsetTransform(
            RenderContext context,
            RenderContext.QuadTransform transform,
            Operation<Void> original,
            @Local PlacedComponent placed
    ) {
        original.call(context, ConnectorColorHelper.wrapOffsetTransform(transform, placed));
    }

    @WrapOperation(
            method = "emitBlockQuads",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/fabricmc/fabric/api/renderer/v1/render/RenderContext;pushTransform(Lnet/fabricmc/fabric/api/renderer/v1/render/RenderContext$QuadTransform;)V",
                    ordinal = 2
            )
    )
    private void powergridColors$wrapOffsetTransform(
            RenderContext context,
            RenderContext.QuadTransform transform,
            Operation<Void> original,
            @Local PlacedComponent placed
    ) {
        original.call(context, ConnectorColorHelper.wrapOffsetTransform(transform, placed));
    }
}
