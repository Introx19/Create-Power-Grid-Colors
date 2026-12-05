package dev.yarik.powergridcolors.mixin;

import dev.yarik.powergridcolors.ColorPreservationHelper;
import dev.yarik.powergridcolors.ITraceColorLayer;
import dev.yarik.powergridcolors.TraceColorHelper;
import net.minecraft.nbt.CompoundTag;
import org.patryk3211.powergrid.circuits.schematic.CircuitLayer;
import org.patryk3211.powergrid.circuits.schematic.CircuitSchematic;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CircuitSchematic.class)
@SuppressWarnings("all")
public class CircuitSchematicMixin {
    @Shadow @Final private CircuitLayer front;
    @Shadow @Final private CircuitLayer back;

    @Unique
    private ColorPreservationHelper.Snapshot powergridColors$pendingSnapshot;

    @Inject(method = "serializeNbt()Lnet/minecraft/nbt/CompoundTag;", at = @At("RETURN"), remap = false)
    private void powergridColors$serializeNbt(CallbackInfoReturnable<CompoundTag> cir) {
        CompoundTag tag = cir.getReturnValue();
        if (tag != null) {
            tag.putBoolean(ColorPreservationHelper.PRESENT_TAG, true);
            TraceColorHelper.serializeColors(tag, (ITraceColorLayer) front, (ITraceColorLayer) back);
        }
    }

    @Inject(method = "serializeSafeNbt()Lnet/minecraft/nbt/CompoundTag;", at = @At("RETURN"), remap = false)
    private void powergridColors$serializeSafeNbt(CallbackInfoReturnable<CompoundTag> cir) {
        CompoundTag tag = cir.getReturnValue();
        if (tag != null) {
            tag.putBoolean(ColorPreservationHelper.PRESENT_TAG, true);
            TraceColorHelper.serializeColors(tag, (ITraceColorLayer) front, (ITraceColorLayer) back);
        }
    }

    @Inject(method = "deserializeNbt(Lnet/minecraft/nbt/CompoundTag;)V", at = @At("HEAD"), remap = false)
    private void powergridColors$beforeDeserializeNbt(CompoundTag tag, CallbackInfo ci) {
        if (tag != null && !ColorPreservationHelper.hasAnyColorData(tag)) {
            powergridColors$pendingSnapshot = ColorPreservationHelper.takeSnapshot((CircuitSchematic) (Object) this);
        } else {
            powergridColors$pendingSnapshot = null;
        }
    }

    @Inject(method = "deserializeNbt(Lnet/minecraft/nbt/CompoundTag;)V", at = @At("RETURN"), remap = false)
    private void powergridColors$deserializeNbt(CompoundTag tag, CallbackInfo ci) {
        if (tag != null) {
            TraceColorHelper.deserializeColors(tag, (ITraceColorLayer) front, (ITraceColorLayer) back);
        }
        if (powergridColors$pendingSnapshot != null) {
            ColorPreservationHelper.restoreColors((CircuitSchematic) (Object) this, powergridColors$pendingSnapshot);
            powergridColors$pendingSnapshot = null;
        }
    }
}
