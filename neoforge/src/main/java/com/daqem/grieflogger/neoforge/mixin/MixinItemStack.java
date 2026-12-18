package com.daqem.grieflogger.neoforge.mixin;

import com.daqem.grieflogger.event.item.BreakItemEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Consumer;

@Mixin(ItemStack.class)
public class MixinItemStack {

    /**
     * NeoForge sends item damage through its own LivingEntity overload, which skips the ServerPlayer overload of
     * hurtAndBreak. All paths end in this method, and it only shrinks the stack when the item breaks.
     */
    @Inject(
            method = "hurtAndBreak(ILnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LivingEntity;Ljava/util/function/Consumer;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;shrink(I)V")
    )
    private void grieflogger$onItemBreak(int damage, ServerLevel level, LivingEntity entity, Consumer<Item> onBreak, CallbackInfo ci) {
        if (entity instanceof Player player) {
            BreakItemEvent.breakItem(player, ((ItemStack) (Object) this).copyWithCount(1));
        }
    }
}
