package com.daqem.grieflogger.event.block;

import com.daqem.grieflogger.model.action.BlockAction;
import com.daqem.grieflogger.util.EntityUtils;
import com.daqem.knot.events.EventsService;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;

public class BlockEvents {

    public static void registerEvents() {
        EventsService.Block.BREAK_BLOCK.register(BreakBlockEvent::breakBlock);
        EventsService.Block.PLACE_BLOCK.register(PlaceBlockEvent::placeBlock);
        EventsService.Block.LEFT_CLICK_BLOCK.register(LeftClickBlockEvent::leftClickBlock);
        EventsService.Block.RIGHT_CLICK_BLOCK.register(RightClickBlockEvent::rightClickBlock);

        EventsService.Server.EXPLOSION_DETONATE_BLOCKS.register((level, explosion, targetBlocks) -> {
            Entity actor = explosion.getIndirectSourceEntity();
            if (actor == null) actor = explosion.getDirectSourceEntity();
            Entity original = explosion.getDirectSourceEntity();
            if (actor == null || original == null) return;

            for (BlockPos pos : targetBlocks) {
                BlockState state = level.getBlockState(pos);
                if (!state.isAir()) {
                    EntityUtils.logBlockAction(level, pos, state, actor, original, BlockAction.BREAK_BLOCK);
                }
            }
        });
    }
}
