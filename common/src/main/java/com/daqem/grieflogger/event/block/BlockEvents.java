package com.daqem.grieflogger.event.block;

import com.daqem.grieflogger.model.action.BlockAction;
import com.daqem.grieflogger.util.EntityUtils;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.entity.Entity;
import com.daqem.knot.events.EventsService;

public class BlockEvents {

    public static void registerEvents() {
        EventsService.Entity.ENDERMAN_PLACE_BLOCK.register((mob, level, pos, state) ->
                EntityUtils.logBlockAction(level, pos, state, mob, mob, BlockAction.PLACE_BLOCK));
        EventsService.Entity.ENDERMAN_PICKUP_BLOCK.register((mob, level, pos, state) ->
                EntityUtils.logBlockAction(level, pos, state, mob, mob, BlockAction.BREAK_BLOCK));
        EventsService.Item.FILL_BUCKET.register((player, stack, level, pos, state) -> {
            if (player instanceof ServerPlayer serverPlayer) BreakBlockEvent.breakBlock(level, pos, state, serverPlayer);
        });
        EventsService.Server.EXPLOSION_BLOCKS.register((level, explosion, blocks) -> {
            Explosion.BlockInteraction interaction = explosion.getBlockInteraction();
            if (interaction != Explosion.BlockInteraction.DESTROY && interaction != Explosion.BlockInteraction.DESTROY_WITH_DECAY) return;
            Entity source = explosion.getDirectSourceEntity();
            if (source == null) return;
            Entity actor = explosion.getIndirectSourceEntity();
            for (var pos : blocks) {
                var state = level.getBlockState(pos);
                if (!state.isAir()) EntityUtils.logBlockAction(level, pos, state, actor == null ? source : actor, source, BlockAction.BREAK_BLOCK);
            }
        });
        EventsService.Block.PLACE_BLOCK_POST.register((level, pos, state, placer) ->
                EntityUtils.logBlockAction(level, pos, state, placer, placer, BlockAction.PLACE_BLOCK));
        EventsService.Block.BREAK_BLOCK.register(BreakBlockEvent::breakBlock);
        EventsService.Block.PLACE_BLOCK.register(PlaceBlockEvent::placeBlock);
        EventsService.Block.LEFT_CLICK_BLOCK.register(LeftClickBlockEvent::leftClickBlock);
        EventsService.Block.RIGHT_CLICK_BLOCK.register(RightClickBlockEvent::rightClickBlock);
    }
}
