package com.daqem.grieflogger.neoforge.mixin;

import com.daqem.grieflogger.event.item.BreakItemEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Consumer;

@Mixin(ItemStack.class)
public class MixinItemStack {

    /**
     * NeoForge sends item damage through its own LivingEntity overloads, which skip the ServerPlayer overload of
     * hurtAndBreak. All paths end in this method, and it only shrinks the stack when the item breaks.
     */
    @Inject(
            method = "applyDamage(ILnet/minecraft/world/entity/LivingEntity;Ljava/util/function/Consumer;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;shrink(I)V")
    )
    private void grieflogger$onItemBreak(int newDamage, LivingEntity entity, Consumer<ItemStack> onBreak, CallbackInfo ci) {
        if (entity instanceof Player player) {
            BreakItemEvent.breakItem(player, ((ItemStack) (Object) this).copyWithCount(1));
        }
    }
}
