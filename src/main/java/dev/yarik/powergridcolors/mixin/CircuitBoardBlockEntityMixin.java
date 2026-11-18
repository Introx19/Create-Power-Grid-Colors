package dev.yarik.powergridcolors.mixin;

import com.simibubi.create.content.schematics.requirement.ItemRequirement;
import dev.yarik.powergridcolors.RegistryAccessHelper;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.state.BlockState;
import org.patryk3211.powergrid.circuits.circuitboard.CircuitBoardBlockEntity;
import org.patryk3211.powergrid.circuits.schematic.CircuitSchematic;
import org.patryk3211.powergrid.collections.ModdedBlocks;
import dev.yarik.powergridcolors.PowergridColors;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CircuitBoardBlockEntity.class)
@SuppressWarnings("all")
public abstract class CircuitBoardBlockEntityMixin {

    @Inject(method = "getRequiredItems", at = @At("HEAD"), cancellable = true, remap = false)
    private void powergridColors$getRequiredItemsSafe(BlockState state, CallbackInfoReturnable<ItemRequirement> cir) {
        CircuitBoardBlockEntity self = (CircuitBoardBlockEntity) (Object) this;
        ItemStack stack = ModdedBlocks.CIRCUIT_BOARD.asStack();
        CircuitSchematic schematic = self.getSchematic();
        if (schematic != null) {
            HolderLookup.Provider provider = RegistryAccessHelper.findRegistryAccess(self.getLevel());
            if (provider != null) {
                try {
                    CompoundTag tag = new CompoundTag();
                    tag.put("Schematic", schematic.serializeSafeNbt(provider));
                    stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
                } catch (Throwable t) {
                    PowergridColors.LOGGER.error("[PowerGrid Colors] Failed to serialize circuit schematic for schematic requirement", t);
                }
            }
        }
        cir.setReturnValue(new ItemRequirement(ItemRequirement.ItemUseType.CONSUME, stack));
    }
}
