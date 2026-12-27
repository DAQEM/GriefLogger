package com.daqem.grieflogger.event;

import com.daqem.grieflogger.player.GriefLoggerServerPlayer;
import net.minecraft.world.InteractionResult;
import com.daqem.grieflogger.database.service.Services;
import com.daqem.grieflogger.model.action.BlockAction;
import com.daqem.knot.events.EventResult;
import com.daqem.knot.events.EventsService;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;

public class EntityEvents {

    public static void registerEvents() {
        EventsService.Server.COMMAND_EXECUTE.register(CommandEvent::performCommand);
        EventsService.Entity.ARMOR_STAND_INTERACT_POST.register((stand, player, location, hand, result) -> {
            if (result == InteractionResult.SUCCESS && !player.isSpectator() && player instanceof GriefLoggerServerPlayer data) {
                Services.BLOCK.insertEntity(data.grieflogger$asServerPlayer().getUUID(), stand.level().dimension().location().toString(),
                        stand.blockPosition(), EntityType.getKey(stand.getType()).toString(), BlockAction.INTERACT_ENTITY);
            }
        });
        EventsService.Entity.PLAYER_KILL_ENTITY.register((serverPlayer, entity, damageSource) -> {
            ResourceLocation entityLocation = EntityType.getKey(entity.getType());
            Services.BLOCK.insertEntity(
                    serverPlayer.getUUID(),
                    entity.level().dimension().location().toString(),
                    entity.blockPosition(),
                    entityLocation.toString(),
                    BlockAction.KILL_ENTITY
            );
            return EventResult.PASS;
        });
    }
}
