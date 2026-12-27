package com.daqem.grieflogger.event.block;

import com.daqem.grieflogger.player.GriefLoggerServerPlayer;
import com.daqem.knot.events.EventResult;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class PlaceBlockEvent {

    public static EventResult placeBlock(Level level, BlockPos pos, BlockState state, Entity placer) {
        if (placer instanceof GriefLoggerServerPlayer serverPlayer) {
            if (serverPlayer.grieflogger$isInspecting()) {
                return EventResult.INTERRUPT_FALSE;
            }
        }
        return EventResult.PASS;
    }
}
