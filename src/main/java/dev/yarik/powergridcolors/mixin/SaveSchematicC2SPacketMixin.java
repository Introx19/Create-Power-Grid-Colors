package dev.yarik.powergridcolors.mixin;

import dev.yarik.powergridcolors.ColorPreservationHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.patryk3211.powergrid.circuits.editor.CircuitDesignTableBlockEntity;
import org.patryk3211.powergrid.circuits.schematic.ISchematicHolder;
import org.patryk3211.powergrid.network.packets.SaveSchematicC2SPacket;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Preserves existing board colors on the server when a creative-mode player without
 * {@code powergrid_colors} edits and saves an {@link ISchematicHolder} (e.g. a placed circuit board).
 */
@Mixin(SaveSchematicC2SPacket.class)
@SuppressWarnings("all")
public class SaveSchematicC2SPacketMixin {
    @Shadow @Final private BlockPos pos;
    @Shadow private CompoundTag nbt;

    @Unique
    private ColorPreservationHelper.Snapshot powergridColors$holderSnapshot;

    @Inject(method = "handle(Lnet/minecraft/server/level/ServerPlayer;)V", at = @At("HEAD"), remap = false)
    private void powergridColors$beforeHandle(ServerPlayer player, CallbackInfo ci) {
        powergridColors$holderSnapshot = null;
        if (player == null || pos == null || nbt == null || ColorPreservationHelper.hasAnyColorData(nbt)) {
            return;
        }
        BlockEntity be = player.serverLevel().getBlockEntity(pos);
        if (be instanceof ISchematicHolder holder && !(be instanceof CircuitDesignTableBlockEntity)) {
            powergridColors$holderSnapshot = ColorPreservationHelper.takeSnapshot(holder.getSchematic());
        }
    }

    @Inject(method = "handle(Lnet/minecraft/server/level/ServerPlayer;)V", at = @At("RETURN"), remap = false)
    private void powergridColors$afterHandle(ServerPlayer player, CallbackInfo ci) {
        if (powergridColors$holderSnapshot == null || player == null || pos == null) {
            powergridColors$holderSnapshot = null;
            return;
        }
        BlockEntity be = player.serverLevel().getBlockEntity(pos);
        if (be instanceof ISchematicHolder holder) {
            ColorPreservationHelper.restoreColors(holder.getSchematic(), powergridColors$holderSnapshot);
            be.setChanged();
            if (be instanceof com.simibubi.create.foundation.blockEntity.SmartBlockEntity smartBe) {
                smartBe.notifyUpdate();
            }
        }
        powergridColors$holderSnapshot = null;
    }
}
