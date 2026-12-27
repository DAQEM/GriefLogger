package com.daqem.grieflogger.event;

import com.daqem.grieflogger.database.service.Services;
import com.daqem.grieflogger.model.action.BlockAction;
import com.daqem.grieflogger.player.GriefLoggerServerPlayer;
import com.daqem.grieflogger.util.EntityUtils;
import com.daqem.knot.events.EventResult;
import com.daqem.knot.events.EventsService;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.ArmorStand;

public class EntityEvents {

    public static void registerEvents() {
        EventsService.Entity.PLAYER_KILL_ENTITY.register((serverPlayer, entity, damageSource) -> {
            Identifier entityLocation = EntityType.getKey(entity.getType());
            Services.BLOCK.insertEntity(
                    serverPlayer.getUUID(),
                    entity.level().dimension().identifier().toString(),
                    entity.blockPosition(),
                    entityLocation.toString(),
                    BlockAction.KILL_ENTITY
            );
            return EventResult.PASS;
        });

        EventsService.Entity.INTERACT_WITH_ENTITY_POST.register((player, entity, hand, location, result) -> {
            if (entity instanceof ArmorStand
                    && (result == InteractionResult.SUCCESS || result == InteractionResult.SUCCESS_SERVER)
                    && player instanceof GriefLoggerServerPlayer glPlayer) {
                Identifier entityLocation = EntityType.getKey(entity.getType());
                Services.BLOCK.insertEntity(
                        glPlayer.grieflogger$asServerPlayer().getUUID(),
                        entity.level().dimension().identifier().toString(),
                        entity.blockPosition(),
                        entityLocation.toString(),
                        BlockAction.INTERACT_ENTITY
                );
            }
        });

        EventsService.Entity.ENDERMAN_TAKE_BLOCK.register((enderman, level, pos, state) ->
                EntityUtils.logBlockAction(level, pos, state, enderman, enderman, BlockAction.BREAK_BLOCK));

        EventsService.Entity.ENDERMAN_LEAVE_BLOCK.register((enderman, level, pos, state) ->
                EntityUtils.logBlockAction(level, pos, state, enderman, enderman, BlockAction.PLACE_BLOCK));
    }
}
