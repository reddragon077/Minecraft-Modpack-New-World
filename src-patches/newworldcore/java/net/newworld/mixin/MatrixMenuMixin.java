package net.newworld.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.MenuType;
import net.newworld.core.MatrixOrigin;
import net.newworld.core.MatrixOrigin.OriginData;
import net.newworld.core.RoomControllerBlockEntity;
import net.newworld.core.RoomControllerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Append the scan origin after the 22 existing values. Sizes already travel in slots 9-11. */
@Mixin(RoomControllerMenu.class)
abstract class MatrixMenuMixin extends AbstractContainerMenu implements MatrixOrigin {
    private OriginData newworldcore$data;

    protected MatrixMenuMixin(MenuType<?> type, int id) { super(type, id); }

    @Inject(method = "<init>(ILnet/minecraft/world/entity/player/Inventory;Lnet/newworld/core/RoomControllerBlockEntity;Lnet/minecraft/world/inventory/ContainerData;)V",
            at = @At("RETURN"))
    private void newworldcore$bind(int id, Inventory inventory, RoomControllerBlockEntity controller,
                                   ContainerData data, CallbackInfo ci) {
        newworldcore$data = new OriginData(controller);
        addDataSlots(newworldcore$data);
    }

    @Override public BlockPos newworldcore$origin() { return newworldcore$data.origin(); }
}
