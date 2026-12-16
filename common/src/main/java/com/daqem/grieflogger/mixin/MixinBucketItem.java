package com.daqem.grieflogger.mixin;

import com.daqem.grieflogger.event.block.BreakBlockEvent;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BucketItem.class)
public class MixinBucketItem {

    // The fluid comes from the block that was there, because the filled buckets of Forge mods have no content field.
    // It is empty for powder snow, and water for a waterlogged block.
    @Inject(
            method = "use(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/InteractionResultHolder;",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/player/Player;awardStat(Lnet/minecraft/stats/Stat;)V",
                    ordinal = 0
            )
    )
    private void onBucketFilled(Level level, Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResultHolder<ItemStack>> cir, @Local BlockState pickedUp, @Local BlockHitResult hitResult) {
        FluidState fluid = pickedUp.getFluidState();
        if (player instanceof ServerPlayer serverPlayer && !fluid.isEmpty()) {
            BreakBlockEvent.breakBlock(level, hitResult.getBlockPos(), fluid.createLegacyBlock(), serverPlayer);
        }
    }
}
