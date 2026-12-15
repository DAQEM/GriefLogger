package com.daqem.grieflogger.mixin;

import com.daqem.grieflogger.event.item.ConsumeItemEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MilkBucketItem;
import net.minecraft.world.item.OminousBottleItem;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// The drinks override finishUsingItem without calling super.
@Mixin({Item.class, MilkBucketItem.class, OminousBottleItem.class, PotionItem.class})
public class ItemMixin {

    // Runs before the stack shrinks, so the last item of a stack is not logged as air.
    @Inject(at = @At("HEAD"), method = "finishUsingItem")
    private void onUse(ItemStack itemStack, Level level, LivingEntity entity, CallbackInfoReturnable<ItemStack> cir) {
        if (entity instanceof Player player) {
            ConsumeItemEvent.consumeItem(player, itemStack.copyWithCount(1));
        }
    }
}
