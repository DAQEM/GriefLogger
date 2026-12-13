package com.daqem.grieflogger.mixin;

import com.daqem.grieflogger.event.item.DropItemEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class MixinLivingEntity {

    // Death drops: Inventory.dropAll and EntityEquipment.dropAll no longer go through ServerPlayer.drop.
    @Inject(method = "createItemStackToDrop(Lnet/minecraft/world/item/ItemStack;ZZ)Lnet/minecraft/world/entity/item/ItemEntity;", at = @At("RETURN"))
    private void grieflogger$onDeathDrop(ItemStack itemStack, boolean randomly, boolean thrownFromHand, CallbackInfoReturnable<ItemEntity> cir) {
        if (randomly && cir.getReturnValue() != null && (Object) this instanceof ServerPlayer player) {
            DropItemEvent.onDropItem(player, cir.getReturnValue());
        }
    }
}
