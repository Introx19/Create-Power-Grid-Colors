package dev.yarik.powergridcolors.mixin;

import com.simibubi.create.content.schematics.requirement.ItemRequirement;
import dev.yarik.powergridcolors.PowergridColors;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.patryk3211.powergrid.circuits.circuitboard.CircuitBoardBlockEntity;
import org.patryk3211.powergrid.circuits.schematic.CircuitSchematic;
import org.patryk3211.powergrid.collections.ModdedBlocks;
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
            try {
                stack.getOrCreateTag().put("Schematic", schematic.serializeSafeNbt());
            } catch (Throwable t) {
                PowergridColors.LOGGER.error("[PowerGrid Colors] Failed to serialize circuit schematic for schematic requirement", t);
            }
        }
        cir.setReturnValue(new ItemRequirement(ItemRequirement.ItemUseType.CONSUME, stack));
    }
}
