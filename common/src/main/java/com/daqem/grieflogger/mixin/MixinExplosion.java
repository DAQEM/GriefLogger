package com.daqem.grieflogger.mixin;

import com.daqem.grieflogger.model.action.BlockAction;
import com.daqem.grieflogger.util.EntityUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(Explosion.class)
public abstract class MixinExplosion {

    @Shadow
    @Final
    private @Nullable Entity source;

    @Shadow
    @Final
    private Level level;

    @Shadow public abstract @Nullable LivingEntity getIndirectSourceEntity();

    @Shadow public abstract Explosion.BlockInteraction getBlockInteraction();

    @Shadow public abstract List<BlockPos> getToBlow();

    // Runs after the entities are hurt and before the blocks are destroyed, on both sides.
    @Inject(method = "finalizeExplosion(Z)V", at = @At("HEAD"))
    private void onFinalizeExplosion(boolean spawnParticles, CallbackInfo ci) {
        if (this.level.isClientSide()) return;

        // The other interactions keep the blocks, or only trigger them, like wind charges do.
        Explosion.BlockInteraction interaction = this.getBlockInteraction();
        if (interaction != Explosion.BlockInteraction.DESTROY && interaction != Explosion.BlockInteraction.DESTROY_WITH_DECAY) return;

        // actor = Who to blame (Player or the Mob itself)
        Entity actor = this.getIndirectSourceEntity();
        if (actor == null) actor = this.source;

        // original = The tool used (TNT, Creeper, etc.)
        Entity original = this.source;

        if (actor == null || original == null) return;

        for (BlockPos pos : this.getToBlow()) {
            BlockState state = this.level.getBlockState(pos);
            if (!state.isAir()) {
                // Pass both to our new utility
                EntityUtils.logBlockAction(this.level, pos, state, actor, original, BlockAction.BREAK_BLOCK);
            }
        }
    }
}