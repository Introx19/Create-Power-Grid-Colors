package dev.yarik.powergridcolors.mixin;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import dev.architectury.networking.NetworkManager;
import dev.yarik.powergridcolors.ColorPreservationHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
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

    @Inject(method = "lambda$handle$0(Ldev/architectury/networking/NetworkManager$PacketContext;)V", at = @At("HEAD"), remap = false)
    private void powergridColors$beforeHandle(NetworkManager.PacketContext context, CallbackInfo ci) {
        powergridColors$holderSnapshot = null;
        if (context == null || pos == null || nbt == null || ColorPreservationHelper.hasAnyColorData(nbt)) {
            return;
        }
        Player player = context.getPlayer();
        if (player == null || player.level() == null) return;
        BlockEntity be = player.level().getBlockEntity(pos);
        if (be instanceof ISchematicHolder holder && !(be instanceof CircuitDesignTableBlockEntity)) {
            powergridColors$holderSnapshot = ColorPreservationHelper.takeSnapshot(holder.getSchematic());
        }
    }

    @Inject(method = "lambda$handle$0(Ldev/architectury/networking/NetworkManager$PacketContext;)V", at = @At("RETURN"), remap = false)
    private void powergridColors$afterHandle(NetworkManager.PacketContext context, CallbackInfo ci) {
        if (powergridColors$holderSnapshot == null || context == null || pos == null) {
            powergridColors$holderSnapshot = null;
            return;
        }
        Player player = context.getPlayer();
        if (player == null || player.level() == null) {
            powergridColors$holderSnapshot = null;
            return;
        }
        BlockEntity be = player.level().getBlockEntity(pos);
        if (be instanceof ISchematicHolder holder) {
            ColorPreservationHelper.restoreColors(holder.getSchematic(), powergridColors$holderSnapshot);
            be.setChanged();
            if (be instanceof SmartBlockEntity smartBe) {
                smartBe.notifyUpdate();
            }
        }
        powergridColors$holderSnapshot = null;
    }
}
